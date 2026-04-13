/*
 * =============================================
 * STEP 3: Configuration — CacheConfig.kt
 * =============================================
 * Configures Caffeine as Spring's caching provider.
 *
 * KEY CONCEPTS:
 * - @EnableCaching → activates Spring's @Cacheable/@CacheEvict support
 * - CaffeineCacheManager → bridges Caffeine into Spring's cache abstraction
 * - TTL (Time To Live) → cached entries expire after a set duration
 *
 * WHY cache exchange rates?
 * The free ExchangeRate API updates once per day. If 100 users request
 * USD→EUR in the same minute, we'd make 100 identical API calls.
 * With caching, we make 1 call and serve the other 99 from memory.
 *
 * WHY Caffeine?
 * It's the fastest Java caching library (written by the author of Guava's cache).
 * Spring Boot auto-detects it on the classpath but we configure it here for
 * explicit control over TTL and cache size.
 */
package com.currencyconverter.config

import com.github.benmanes.caffeine.cache.Caffeine
import org.springframework.cache.CacheManager
import org.springframework.cache.annotation.EnableCaching
import org.springframework.cache.caffeine.CaffeineCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.concurrent.TimeUnit

/* @EnableCaching → tells Spring to look for @Cacheable, @CacheEvict, @CachePut
 * annotations on methods and wrap them with caching behavior. Without this,
 * those annotations are ignored. */
@Configuration
@EnableCaching
class CacheConfig {

    /* Create the Caffeine cache spec — like configuring a HashMap that
     * automatically removes old entries and limits its size. */
    @Bean
    fun caffeineConfig(): Caffeine<Any, Any> {
        return Caffeine.newBuilder()
            /* expireAfterWrite → cached data becomes stale after 1 hour.
             * WHY 1 hour? The API updates daily, so 1-hour cache is fresh enough
             * while dramatically reducing API calls during peak usage. */
            .expireAfterWrite(1, TimeUnit.HOURS)

            /* maximumSize → store at most 50 cached entries.
             * Each entry is one base currency's rates (e.g., USD rates, EUR rates).
             * 50 covers the most popular currencies with room to spare.
             * WHY limit size? Prevent unbounded memory growth if someone
             * queries every possible currency. */
            .maximumSize(50)
    }

    /* CacheManager → Spring's abstraction over caching implementations.
     * @Cacheable methods delegate to this manager to store/retrieve entries.
     * CaffeineCacheManager wraps our Caffeine config into Spring's interface. */
    @Bean
    fun cacheManager(caffeine: Caffeine<Any, Any>): CacheManager {
        val manager = CaffeineCacheManager()
        manager.setCaffeine(caffeine)
        return manager
    }
}
