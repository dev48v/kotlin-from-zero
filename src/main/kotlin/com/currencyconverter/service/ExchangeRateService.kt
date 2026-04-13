/*
 * =============================================
 * STEP 4: Service Layer — ExchangeRateService.kt
 * =============================================
 * The business logic layer. Calls the external ExchangeRate API,
 * processes the data, and returns clean results to the controller.
 *
 * KEY CONCEPTS:
 * - @Service → registers this class as a Spring bean (auto-discovered via component scan)
 * - @Value → injects values from application.properties into fields
 * - @Cacheable → Spring checks the cache before calling the method. If cached, returns
 *   the cached value. If not, calls the method and stores the result.
 * - RestTemplate.getForObject() → HTTP GET that auto-deserializes JSON to a Kotlin object
 *
 * ARCHITECTURE ROLE:
 * Controller → [Service] → External API
 *                ↓
 *             Cache (Caffeine)
 *
 * WHY a separate service layer?
 * 1. Controllers should only handle HTTP concerns (request/response)
 * 2. Business logic lives here (rate lookup, conversion math, validation)
 * 3. Caching is transparent to the controller — it just calls the service
 * 4. Easy to test: mock the RestTemplate, test the math independently
 */
package com.currencyconverter.service

import com.currencyconverter.exception.CurrencyNotFoundException
import com.currencyconverter.exception.ExchangeRateApiException
import com.currencyconverter.model.BatchConversionRequest
import com.currencyconverter.model.BatchConversionResult
import com.currencyconverter.model.ConversionRequest
import com.currencyconverter.model.ConversionResult
import com.currencyconverter.model.ExchangeRateResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import kotlin.math.round

@Service
class ExchangeRateService(
    /* Constructor injection → Spring automatically passes the RestTemplate bean
     * we defined in AppConfig. WHY constructor injection? It makes dependencies
     * explicit and the class easy to test (just pass a mock RestTemplate). */
    private val restTemplate: RestTemplate,

    /* @Value → reads "exchange.api.base-url" from application.properties.
     * The "\${...}" syntax is Spring's property placeholder.
     * Result: baseUrl = "https://open.er-api.com/v6/latest" */
    @Value("\${exchange.api.base-url}")
    private val baseUrl: String
) {

    /*
     * Fetch exchange rates for a base currency from the external API.
     *
     * @Cacheable("rates") → Spring intercepts this method call:
     *   1. Checks if "rates" cache has an entry with key = baseCurrency
     *   2. If YES → returns cached value (skips the method entirely)
     *   3. If NO → calls the method, stores result in cache, returns it
     *
     * The #baseCurrency in the key expression is a SpEL (Spring Expression Language)
     * reference to the method parameter. Each currency gets its own cache entry.
     *
     * WHY cache at the service level?
     * The API updates once daily. Without caching, every HTTP request to our API
     * would trigger an HTTP call to the external API — slow and wasteful.
     */
    @Cacheable(value = ["rates"], key = "#baseCurrency")
    fun getRates(baseCurrency: String): ExchangeRateResponse {
        /* Build the full URL: "https://open.er-api.com/v6/latest/USD"
         * uppercase() → make the request case-insensitive (usd → USD) */
        val url = "$baseUrl/${baseCurrency.uppercase()}"

        /* getForObject() → sends HTTP GET, receives JSON, deserializes to ExchangeRateResponse.
         * Jackson + jackson-module-kotlin handles the JSON → data class conversion.
         * If the API is down or returns an error, this throws an exception (handled in STEP 6). */
        val response = restTemplate.getForObject(url, ExchangeRateResponse::class.java)

        /* Elvis operator (?:) → if response is null, throw an exception.
         * WHY? getForObject can return null if the response body is empty.
         * We want to fail explicitly rather than propagate a null. */
        return response ?: throw ExchangeRateApiException("Empty response for $baseCurrency")
    }

    /*
     * Convert an amount from one currency to another.
     *
     * MATH:
     * If 1 USD = 0.856 EUR and 1 USD = 93.18 INR, then:
     * EUR → INR = 93.18 / 0.856 = 108.88
     *
     * So: rate = targetRate / sourceRate (using USD as the common base)
     *
     * WHY fetch USD rates specifically?
     * The free API returns rates relative to one base currency.
     * Using USD as the base, we can derive any cross-rate:
     * fromRate = rates[from] (e.g., EUR = 0.856)
     * toRate = rates[to] (e.g., INR = 93.18)
     * crossRate = toRate / fromRate
     */
    fun convert(request: ConversionRequest): ConversionResult {
        val from = request.from.uppercase()
        val to = request.to.uppercase()

        /* Fetch rates with the source currency as base.
         * This way, the rate for the target currency IS the conversion rate directly.
         * No cross-rate math needed — the API does it for us. */
        val response = getRates(from)

        /* Look up the target currency's rate from the response.
         * rates["EUR"] when base is USD → 0.856 (meaning 1 USD = 0.856 EUR) */
        val rate = response.rates[to]
            ?: throw CurrencyNotFoundException(to)

        /* Calculate the converted amount and round to 4 decimal places.
         * round(x * 10000) / 10000 → keeps 4 decimal places.
         * Example: 100 USD × 0.856 = 85.6000 EUR */
        val convertedAmount = round(request.amount * rate * 10000) / 10000

        return ConversionResult(
            from = from,
            to = to,
            amount = request.amount,
            rate = rate,
            convertedAmount = convertedAmount,
            lastUpdated = response.timeLastUpdate
        )
    }

    /*
     * Batch convert one currency to multiple targets at once.
     *
     * WHY a batch endpoint?
     * If a user wants USD → EUR, GBP, INR, JPY, making 4 separate API calls
     * would be slow. Batch conversion fetches rates once and converts to all
     * targets in a single response.
     *
     * Kotlin's .map {} is like a loop that transforms each element:
     * [EUR, GBP, INR] → [SingleConversion(EUR), SingleConversion(GBP), SingleConversion(INR)]
     */
    fun batchConvert(request: BatchConversionRequest): BatchConversionResult {
        val from = request.from.uppercase()
        /* Fetch rates once for the source currency — cached after the first call */
        val response = getRates(from)

        /* .map {} → transform each target currency code into a SingleConversion result.
         * This is Kotlin's functional style — no for-loop needed. */
        val conversions = request.to.map { targetCurrency ->
            val to = targetCurrency.uppercase()
            val rate = response.rates[to]
                ?: throw CurrencyNotFoundException(to)
            val convertedAmount = round(request.amount * rate * 10000) / 10000

            BatchConversionResult.SingleConversion(
                to = to,
                rate = rate,
                convertedAmount = convertedAmount
            )
        }

        return BatchConversionResult(
            from = from,
            amount = request.amount,
            conversions = conversions,
            lastUpdated = response.timeLastUpdate
        )
    }

    /*
     * Get a sorted list of all supported currency codes.
     * Fetches USD rates (always available) and extracts the keys.
     *
     * WHY USD as the base?
     * USD is the most commonly used base currency. The API always has it,
     * and it returns rates for all 160+ supported currencies.
     */
    fun getSupportedCurrencies(): List<String> {
        val response = getRates("USD")
        /* .keys → Set<String> of all currency codes
         * .sorted() → alphabetical order for predictable API responses */
        return response.rates.keys.sorted()
    }
}
