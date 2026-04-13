/*
 * =============================================
 * STEP 6: Custom Exceptions — CurrencyNotFoundException.kt
 * =============================================
 * A specific exception for when a currency code doesn't exist.
 *
 * KEY CONCEPTS:
 * - Custom exceptions → more meaningful than generic RuntimeException
 * - The exception handler (GlobalExceptionHandler) catches this and returns HTTP 404
 *
 * WHY custom exceptions instead of throwing generic ones?
 * 1. The global handler can catch specific types and return the right HTTP status
 * 2. Error messages are consistent across the API
 * 3. The code is self-documenting: "throw CurrencyNotFoundException" is clearer
 *    than "throw RuntimeException("currency not found")"
 */
package com.currencyconverter.exception

/* RuntimeException → unchecked exception (no need to declare in method signatures).
 * Kotlin doesn't have checked exceptions at all, so this is the standard base class. */
class CurrencyNotFoundException(currency: String) :
    RuntimeException("Currency not found: $currency. Use GET /api/currencies for valid codes.")
