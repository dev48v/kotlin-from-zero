/*
 * =============================================
 * STEP 3: Configuration — AppConfig.kt
 * =============================================
 * Defines Spring beans that don't fit neatly into @Service or @Controller.
 *
 * KEY CONCEPTS:
 * - @Configuration → marks this class as a source of bean definitions
 * - @Bean → the method's return value becomes a Spring-managed singleton
 * - RestTemplate → Spring's HTTP client for calling external APIs
 *
 * WHY a @Configuration class?
 * RestTemplate isn't auto-configured by Spring Boot (unlike RestClient).
 * We need to explicitly create it and register it as a bean so Spring
 * can inject it wherever we need it (the service layer).
 *
 * WHY RestTemplate instead of WebClient?
 * RestTemplate is synchronous (blocking) — simpler to understand for beginners.
 * WebClient is reactive (non-blocking) — more powerful but adds complexity.
 * For a learning project calling one external API, RestTemplate is perfect.
 */
package com.currencyconverter.config

import org.springframework.boot.web.client.RestTemplateBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
class AppConfig {

    /* @Bean → Spring calls this method once at startup, stores the returned
     * RestTemplate, and injects it into any class that asks for it.
     *
     * RestTemplateBuilder → a fluent builder provided by Spring Boot.
     * WHY use the builder instead of `RestTemplate()`?
     * The builder lets us configure timeouts, interceptors, and error handlers
     * in a clean, chainable way. */
    @Bean
    fun restTemplate(builder: RestTemplateBuilder): org.springframework.web.client.RestTemplate {
        return builder
            /* Connection timeout → how long to wait for a TCP connection to the API server.
             * If the server doesn't respond within 5 seconds, fail fast. */
            .connectTimeout(Duration.ofSeconds(5))

            /* Read timeout → how long to wait for the API to send back data.
             * Exchange rate APIs are fast, so 5 seconds is generous. */
            .readTimeout(Duration.ofSeconds(5))

            .build()
    }
}
