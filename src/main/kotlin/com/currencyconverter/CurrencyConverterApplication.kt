/*
 * =============================================
 * STEP 1: Application Entry Point — CurrencyConverterApplication.kt
 * =============================================
 * This is where Spring Boot starts. One annotation, one function — that's it.
 *
 * KEY CONCEPTS:
 * - @SpringBootApplication → combines 3 annotations:
 *   1. @Configuration → this class can define beans
 *   2. @EnableAutoConfiguration → Spring configures itself based on dependencies
 *   3. @ComponentScan → Spring finds all @Controller, @Service, etc. in this package
 *
 * WHY so little code?
 * Spring Boot's "convention over configuration" philosophy. It scans the classpath,
 * sees spring-boot-starter-web, and automatically sets up Tomcat, Jackson, and MVC.
 * We only write code for what's different from the defaults.
 *
 * WHAT WE'RE BUILDING:
 * A Currency Converter REST API that fetches live exchange rates from the
 * free ExchangeRate API (open.er-api.com) and lets users convert between
 * 160+ currencies. No API key needed.
 *
 * ARCHITECTURE:
 * Client (HTTP) → Controller (routes) → Service (business logic) → External API
 *                                     ↓
 *                               Cache (Caffeine)
 */
package com.currencyconverter

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/* @SpringBootApplication = the "start here" marker for Spring Boot.
 * Spring will scan this package (com.currencyconverter) and all sub-packages
 * for components to register in the application context. */
@SpringBootApplication
class CurrencyConverterApplication

/* main() → the JVM entry point. runApplication<T>() is Kotlin's version of
 * SpringApplication.run(T::class.java, args). It boots up the embedded
 * Tomcat server and starts accepting HTTP requests. */
fun main(args: Array<String>) {
    runApplication<CurrencyConverterApplication>(*args)
}
