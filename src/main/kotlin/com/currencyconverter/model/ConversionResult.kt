/*
 * =============================================
 * STEP 2: Data Classes — ConversionResult.kt
 * =============================================
 * The response sent back to the client after a conversion.
 *
 * KEY CONCEPTS:
 * - Kotlin data classes auto-generate toString() → great for logging
 * - Jackson serializes data classes to JSON automatically
 * - All fields are val (immutable) → thread-safe by design
 *
 * WHY include both rate and convertedAmount?
 * The client might want to display: "1 USD = 0.856 EUR" (the rate)
 * AND "100 USD = 85.60 EUR" (the converted amount). Including both
 * saves the client from doing the math.
 *
 * EXAMPLE JSON OUTPUT:
 * {
 *   "from": "USD",
 *   "to": "EUR",
 *   "amount": 100.0,
 *   "rate": 0.856,
 *   "convertedAmount": 85.6,
 *   "lastUpdated": "Mon, 14 Apr 2025 00:00:01 +0000"
 * }
 */
package com.currencyconverter.model

data class ConversionResult(

    /* Source currency code (e.g., "USD") */
    val from: String,

    /* Target currency code (e.g., "EUR") */
    val to: String,

    /* Original amount the user wants to convert */
    val amount: Double,

    /* The exchange rate from source to target (e.g., 0.856 for USD→EUR) */
    val rate: Double,

    /* The final converted amount = amount × rate
     * Rounded to 4 decimal places for readability */
    val convertedAmount: Double,

    /* When the exchange rate was last updated by the API provider */
    val lastUpdated: String
)
