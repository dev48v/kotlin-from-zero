/*
 * =============================================
 * STEP 6: Custom Exceptions — ExchangeRateApiException.kt
 * =============================================
 * Thrown when the external ExchangeRate API is unreachable or returns an error.
 *
 * WHY separate from CurrencyNotFoundException?
 * Different root cause = different HTTP status:
 * - CurrencyNotFoundException → 404 (client sent a bad currency code)
 * - ExchangeRateApiException → 502 Bad Gateway (our upstream dependency failed)
 *
 * The 502 status tells API consumers: "It's not your fault. Our data source
 * is having issues. Try again later."
 */
package com.currencyconverter.exception

class ExchangeRateApiException(message: String) :
    RuntimeException("Exchange rate API error: $message")
