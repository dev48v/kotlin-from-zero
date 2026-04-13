/*
 * =============================================
 * STEP 7: Batch Conversion — BatchConversionResult.kt
 * =============================================
 * Response for batch conversion — one source, multiple targets.
 *
 * EXAMPLE JSON OUTPUT:
 * {
 *   "from": "USD",
 *   "amount": 100.0,
 *   "conversions": [
 *     {"to": "EUR", "rate": 0.856, "convertedAmount": 85.6},
 *     {"to": "GBP", "rate": 0.746, "convertedAmount": 74.6},
 *     {"to": "INR", "rate": 93.18, "convertedAmount": 9318.0}
 *   ],
 *   "lastUpdated": "Mon, 14 Apr 2025 00:00:01 +0000"
 * }
 *
 * WHY nest conversions in a list?
 * Clean JSON structure. The client can iterate over "conversions" to build
 * a comparison table. The "from" and "amount" aren't repeated per entry.
 */
package com.currencyconverter.model

data class BatchConversionResult(

    /* Source currency */
    val from: String,

    /* Original amount */
    val amount: Double,

    /* List of conversion results — one per target currency */
    val conversions: List<SingleConversion>,

    /* When rates were last updated */
    val lastUpdated: String
) {
    /* Nested data class → only used inside BatchConversionResult.
     * Keeps the API response clean without polluting the model package
     * with a class that's only meaningful in this context. */
    data class SingleConversion(
        val to: String,
        val rate: Double,
        val convertedAmount: Double
    )
}
