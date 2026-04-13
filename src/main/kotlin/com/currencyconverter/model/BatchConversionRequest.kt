/*
 * =============================================
 * STEP 7: Batch Conversion — BatchConversionRequest.kt
 * =============================================
 * Allows converting one currency to multiple targets in a single request.
 *
 * KEY CONCEPTS:
 * - List<String> → Kotlin's immutable list type (can't add/remove after creation)
 * - This enables: "How much is 100 USD in EUR, GBP, INR, and JPY?"
 *
 * EXAMPLE USAGE:
 * GET /api/convert/batch?from=USD&to=EUR,GBP,INR,JPY&amount=100
 *
 * WHY batch conversion?
 * Real apps (travel, finance) often need to show one amount in multiple
 * currencies side by side. Making separate API calls for each would be
 * slow and wasteful. One batch call fetches rates once and converts to all targets.
 */
package com.currencyconverter.model

data class BatchConversionRequest(

    /* Source currency code */
    val from: String,

    /* Target currency codes — multiple currencies to convert to */
    val to: List<String>,

    /* Amount to convert (defaults to 1.0) */
    val amount: Double = 1.0
)
