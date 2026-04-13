/*
 * =============================================
 * STEP 2: Data Classes — ConversionRequest.kt
 * =============================================
 * Represents a currency conversion request from the client.
 *
 * KEY CONCEPTS:
 * - Default parameter values → Kotlin lets you set defaults in the constructor.
 *   If the client doesn't send "amount", it defaults to 1.0.
 * - val → immutable properties. Once created, they can't be changed.
 *
 * WHY a separate request class?
 * Clean separation of concerns. The controller receives this object,
 * validates it, and passes it to the service. If we later add validation
 * annotations (@Min, @NotBlank), they go here — not scattered in the controller.
 *
 * EXAMPLE USAGE:
 * GET /api/convert?from=USD&to=EUR&amount=100
 * Spring automatically creates: ConversionRequest(from="USD", to="EUR", amount=100.0)
 */
package com.currencyconverter.model

data class ConversionRequest(

    /* The source currency code (e.g., "USD", "EUR", "GBP").
     * Will be converted to uppercase in the service layer to be case-insensitive. */
    val from: String,

    /* The target currency code to convert to. */
    val to: String,

    /* The amount to convert. Defaults to 1.0 so users can quickly check rates.
     * WHY Double? Exchange rates have decimal places. BigDecimal would be more
     * precise for financial apps, but Double is simpler for a learning project. */
    val amount: Double = 1.0
)
