/*
 * =============================================
 * STEP 5: REST Controller — CurrencyController.kt
 * =============================================
 * Handles incoming HTTP requests and delegates to the service layer.
 *
 * KEY CONCEPTS:
 * - @RestController → combines @Controller + @ResponseBody.
 *   Every method's return value is serialized to JSON automatically.
 * - @RequestMapping → base URL path for all endpoints in this controller
 * - @GetMapping → maps HTTP GET requests to specific methods
 * - @RequestParam → extracts query parameters from the URL
 * - ResponseEntity → wraps the response with HTTP status code + headers
 *
 * ENDPOINTS:
 * GET /api/rates/{base}              → exchange rates for a base currency
 * GET /api/convert?from=X&to=Y&amount=Z → convert between currencies
 * GET /api/currencies                → list all supported currency codes
 *
 * REQUEST FLOW:
 * Client → [Controller] → Service → ExchangeRate API
 *              ↓
 *         JSON Response (via Jackson)
 *
 * WHY @RestController instead of @Controller?
 * @Controller returns view names (HTML templates). @RestController returns
 * data directly — perfect for APIs. Every method automatically gets
 * @ResponseBody, which tells Spring to serialize the return value to JSON.
 */
package com.currencyconverter.controller

import com.currencyconverter.model.BatchConversionRequest
import com.currencyconverter.model.BatchConversionResult
import com.currencyconverter.model.ConversionRequest
import com.currencyconverter.model.ConversionResult
import com.currencyconverter.model.ExchangeRateResponse
import com.currencyconverter.service.ExchangeRateService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/* @RestController → "I'm a REST API controller. Serialize my return values to JSON."
 * @RequestMapping("/api") → all endpoints start with /api */
@RestController
@RequestMapping("/api")
class CurrencyController(
    /* Constructor injection → Spring passes the ExchangeRateService bean.
     * private val → immutable reference, only this class can access it. */
    private val exchangeRateService: ExchangeRateService
) {

    /*
     * GET /api/rates/{base}
     * Example: GET /api/rates/USD → returns all exchange rates for USD
     *
     * @PathVariable → extracts {base} from the URL path.
     * Unlike @RequestParam (query string), @PathVariable is part of the URL itself.
     *
     * ResponseEntity.ok() → wraps the response in HTTP 200 OK.
     * WHY ResponseEntity instead of returning the object directly?
     * It gives us control over the HTTP status code and headers.
     * For error cases, we'll return 400 or 500 instead of 200.
     */
    @GetMapping("/rates/{base}")
    fun getRates(@PathVariable base: String): ResponseEntity<ExchangeRateResponse> {
        val rates = exchangeRateService.getRates(base)
        return ResponseEntity.ok(rates)
    }

    /*
     * GET /api/convert?from=USD&to=EUR&amount=100
     * Example: GET /api/convert?from=USD&to=INR&amount=50
     *
     * @RequestParam → extracts query parameters from the URL after the "?".
     * - from: source currency (required)
     * - to: target currency (required)
     * - amount: how much to convert (optional, defaults to 1.0)
     *
     * WHY use @RequestParam with defaultValue?
     * The defaultValue makes "amount" optional. If the client doesn't send it,
     * we assume they want to see the rate for 1 unit (e.g., "1 USD = ? EUR").
     */
    @GetMapping("/convert")
    fun convert(
        @RequestParam from: String,
        @RequestParam to: String,
        @RequestParam(defaultValue = "1.0") amount: Double
    ): ResponseEntity<ConversionResult> {
        /* Build a ConversionRequest from the query parameters.
         * WHY not accept ConversionRequest directly?
         * Spring can bind @RequestParam to individual method parameters,
         * which makes the Swagger/OpenAPI docs clearer for API consumers. */
        val request = ConversionRequest(from = from, to = to, amount = amount)
        val result = exchangeRateService.convert(request)
        return ResponseEntity.ok(result)
    }

    /*
     * GET /api/convert/batch?from=USD&to=EUR,GBP,INR,JPY&amount=100
     * Convert one currency to multiple targets in a single request.
     *
     * @RequestParam to: List<String> → Spring splits comma-separated values automatically.
     * "EUR,GBP,INR" becomes listOf("EUR", "GBP", "INR").
     *
     * WHY a batch endpoint?
     * Travel apps show "100 USD = ? in EUR, GBP, JPY, INR" side by side.
     * One batch call is faster than 4 separate /api/convert calls.
     */
    @GetMapping("/convert/batch")
    fun batchConvert(
        @RequestParam from: String,
        @RequestParam to: List<String>,
        @RequestParam(defaultValue = "1.0") amount: Double
    ): ResponseEntity<BatchConversionResult> {
        val request = BatchConversionRequest(from = from, to = to, amount = amount)
        val result = exchangeRateService.batchConvert(request)
        return ResponseEntity.ok(result)
    }

    /*
     * GET /api/currencies
     * Returns a sorted list of all 160+ supported currency codes.
     *
     * Example response: ["AED", "AFN", "ALL", "AMD", ..., "ZWL"]
     *
     * WHY a dedicated endpoint?
     * Frontend apps need this to populate dropdown menus. Rather than
     * hardcoding currency lists (which go stale), we fetch from the API.
     */
    @GetMapping("/currencies")
    fun getCurrencies(): ResponseEntity<List<String>> {
        val currencies = exchangeRateService.getSupportedCurrencies()
        return ResponseEntity.ok(currencies)
    }
}
