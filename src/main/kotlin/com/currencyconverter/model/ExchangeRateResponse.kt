/*
 * =============================================
 * STEP 2: Data Classes — ExchangeRateResponse.kt
 * =============================================
 * This data class maps to the JSON response from open.er-api.com.
 *
 * KEY CONCEPTS:
 * - data class → Kotlin's way to create a class whose main purpose is holding data.
 *   The compiler auto-generates equals(), hashCode(), toString(), and copy().
 * - @JsonProperty → tells Jackson "this JSON field name maps to this Kotlin property"
 * - @JsonIgnoreProperties(ignoreUnknown = true) → don't crash if the API adds new fields
 *
 * SAMPLE API RESPONSE (from open.er-api.com/v6/latest/USD):
 * {
 *   "result": "success",
 *   "base_code": "USD",
 *   "time_last_update_utc": "Mon, 14 Apr 2025 00:00:01 +0000",
 *   "rates": { "EUR": 0.856, "GBP": 0.746, "INR": 93.18, ... }
 * }
 *
 * WHY data class instead of a regular class?
 * Data classes are immutable by convention (use val, not var). They express
 * intent: "this is a container for data, not behavior." Perfect for API responses.
 */
package com.currencyconverter.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

/* @JsonIgnoreProperties → safety net. If the API adds fields we haven't mapped,
 * Jackson won't throw an exception. It just ignores them. */
@JsonIgnoreProperties(ignoreUnknown = true)
data class ExchangeRateResponse(

    /* "result" in JSON → tells us if the API call succeeded.
     * Values: "success" or "error" */
    val result: String,

    /* "base_code" in JSON → the base currency we requested rates for.
     * @JsonProperty maps the snake_case JSON name to our camelCase property. */
    @JsonProperty("base_code")
    val baseCode: String,

    /* "time_last_update_utc" → when these rates were last refreshed.
     * The free API updates once every 24 hours at midnight UTC. */
    @JsonProperty("time_last_update_utc")
    val timeLastUpdate: String,

    /* "rates" → a Map of currency code to exchange rate.
     * Example: {"EUR": 0.856, "GBP": 0.746, "INR": 93.18}
     * Map<String, Double> is perfect because currency codes are strings
     * and exchange rates are decimal numbers. */
    val rates: Map<String, Double>
)
