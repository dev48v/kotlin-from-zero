/*
 * =============================================
 * STEP 6: Global Exception Handler — GlobalExceptionHandler.kt
 * =============================================
 * Catches exceptions thrown anywhere in the application and converts them
 * into clean, consistent JSON error responses.
 *
 * KEY CONCEPTS:
 * - @RestControllerAdvice → "advice" that wraps all @RestController methods.
 *   Think of it as a try-catch around every controller endpoint.
 * - @ExceptionHandler → maps a specific exception type to a handler method.
 *   Spring matches the thrown exception to the most specific handler.
 *
 * WITHOUT this class, Spring Boot returns ugly default error pages with
 * stack traces. That's bad for APIs because:
 * 1. Stack traces leak internal details (security risk)
 * 2. Inconsistent error format makes client-side parsing hard
 * 3. No useful information for the API consumer
 *
 * WITH this class, every error returns:
 * { "error": "human-readable message", "status": 404 }
 *
 * EXCEPTION MATCHING ORDER:
 * Spring picks the most specific handler first:
 * 1. CurrencyNotFoundException → 404
 * 2. ExchangeRateApiException → 502
 * 3. IllegalArgumentException → 400
 * 4. Exception (catch-all) → 500
 */
package com.currencyconverter.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/* @RestControllerAdvice → combines @ControllerAdvice + @ResponseBody.
 * All return values are serialized to JSON automatically. */
@RestControllerAdvice
class GlobalExceptionHandler {

    /*
     * ErrorResponse → a simple data class for consistent error JSON.
     * WHY not use Spring's default ProblemDetail?
     * ProblemDetail (RFC 7807) is more standard but more verbose.
     * For a learning project, a simple {error, status} is clearer.
     */
    data class ErrorResponse(
        val error: String,
        val status: Int
    )

    /* Client sent an invalid currency code → 404 Not Found */
    @ExceptionHandler(CurrencyNotFoundException::class)
    fun handleCurrencyNotFound(ex: CurrencyNotFoundException): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(
            error = ex.message ?: "Currency not found",
            status = HttpStatus.NOT_FOUND.value()
        )
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body)
    }

    /* External API failed → 502 Bad Gateway
     * WHY 502? Our server is working fine, but the upstream service it depends
     * on (ExchangeRate API) is unavailable. 502 communicates this clearly. */
    @ExceptionHandler(ExchangeRateApiException::class)
    fun handleApiError(ex: ExchangeRateApiException): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(
            error = ex.message ?: "External API error",
            status = HttpStatus.BAD_GATEWAY.value()
        )
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body)
    }

    /* Bad request parameters → 400 Bad Request
     * Catches: missing required params, invalid amount, unknown currency in conversion */
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleBadRequest(ex: IllegalArgumentException): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(
            error = ex.message ?: "Bad request",
            status = HttpStatus.BAD_REQUEST.value()
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body)
    }

    /* Catch-all → 500 Internal Server Error
     * WHY a catch-all? We never want an unhandled exception to return a stack trace.
     * This ensures every error gets a clean JSON response. */
    @ExceptionHandler(Exception::class)
    fun handleGeneral(ex: Exception): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(
            error = "Internal server error: ${ex.message}",
            status = HttpStatus.INTERNAL_SERVER_ERROR.value()
        )
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body)
    }
}
