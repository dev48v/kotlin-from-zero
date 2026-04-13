# KotlinFromZero — Currency Converter REST API

A real Currency Converter API built with **Kotlin + Spring Boot** that fetches live exchange rates for 160+ currencies. No API key needed.

> Part of the [TechFromZero](https://dev48v.infy.uk/techfromzero.php) series — Day 14.

## Quick Start

```bash
git clone https://github.com/dev48v/kotlin-from-zero.git
cd kotlin-from-zero
./gradlew bootRun
```

The API starts at `http://localhost:8080`.

## Prerequisites

- **JDK 17+** (download from [Adoptium](https://adoptium.net/))
- That's it. Gradle wrapper is included — no need to install Gradle.

## API Endpoints

### Get Exchange Rates
```bash
curl http://localhost:8080/api/rates/USD
```

### Convert Currency
```bash
# Convert 100 USD to EUR
curl "http://localhost:8080/api/convert?from=USD&to=EUR&amount=100"
```
Response:
```json
{
  "from": "USD",
  "to": "EUR",
  "amount": 100.0,
  "rate": 0.856,
  "convertedAmount": 85.6,
  "lastUpdated": "Mon, 14 Apr 2025 00:00:01 +0000"
}
```

### Batch Conversion
```bash
# Convert 100 USD to EUR, GBP, INR, and JPY at once
curl "http://localhost:8080/api/convert/batch?from=USD&to=EUR,GBP,INR,JPY&amount=100"
```

### List All Currencies
```bash
curl http://localhost:8080/api/currencies
```

## How to Follow Along

Each commit is one step. Read them in order:

```bash
git log --oneline --reverse
```

| Step | What You'll Learn |
|------|-------------------|
| 1 | Spring Boot + Kotlin project scaffold with Gradle |
| 2 | Kotlin `data class` — immutable DTOs with auto-generated equals/hashCode |
| 3 | `@Bean` configuration — RestTemplate + Caffeine cache setup |
| 4 | `@Service` layer — external API calls + `@Cacheable` caching |
| 5 | `@RestController` — REST endpoints with `@GetMapping`, `@PathVariable`, `@RequestParam` |
| 6 | `@RestControllerAdvice` — global error handling with typed exceptions |
| 7 | Batch conversion — `List<String>` params + Kotlin `.map {}` |
| 8 | This README |

## Project Structure

```
src/main/kotlin/com/currencyconverter/
├── CurrencyConverterApplication.kt    ← STEP 1: Entry point (@SpringBootApplication)
├── config/
│   ├── AppConfig.kt                   ← STEP 3: RestTemplate bean with timeouts
│   └── CacheConfig.kt                ← STEP 3: Caffeine cache (1hr TTL, max 50)
├── model/
│   ├── ExchangeRateResponse.kt        ← STEP 2: Maps external API JSON response
│   ├── ConversionRequest.kt           ← STEP 2: Client conversion request
│   ├── ConversionResult.kt            ← STEP 2: Single conversion response
│   ├── BatchConversionRequest.kt      ← STEP 7: Multi-currency request
│   └── BatchConversionResult.kt       ← STEP 7: Multi-currency response
├── service/
│   └── ExchangeRateService.kt         ← STEP 4: Business logic + API calls + caching
├── controller/
│   └── CurrencyController.kt          ← STEP 5: REST endpoints
└── exception/
    ├── CurrencyNotFoundException.kt   ← STEP 6: 404 for invalid currencies
    ├── ExchangeRateApiException.kt    ← STEP 6: 502 for API failures
    └── GlobalExceptionHandler.kt      ← STEP 6: Catches all exceptions → JSON
```

## Architecture

```
Client (HTTP)
    ↓
CurrencyController          ← Routes requests to service
    ↓
ExchangeRateService         ← Business logic + conversion math
    ↓                ↓
Caffeine Cache    RestTemplate → open.er-api.com (free, no key)
(1hr TTL)           (5s timeout)
```

## Kotlin Features Used

| Feature | Where | Why |
|---------|-------|-----|
| `data class` | All model classes | Auto equals/hashCode/toString/copy |
| `val` (immutable) | Everywhere | Thread-safe, predictable code |
| Default parameters | `ConversionRequest(amount = 1.0)` | Optional fields without overloads |
| String templates | `"$baseUrl/${currency}"` | Cleaner than concatenation |
| Elvis operator `?:` | Service null checks | Concise null handling |
| `.map {}` | Batch conversion | Functional collection transformation |
| Extension functions | `runApplication<T>()` | Kotlin-idiomatic Spring Boot startup |

## Tech Stack

- **Kotlin 1.9** — concise, safe JVM language
- **Spring Boot 3.5** — production-ready framework
- **Caffeine** — high-performance in-memory cache
- **Jackson + Kotlin module** — JSON serialization
- **Open ExchangeRate API** — free, no key, 160+ currencies

## Next Steps

After completing this project, try:
- Add a **frontend** with Thymeleaf or React
- Switch to **WebClient** for non-blocking HTTP calls
- Add **Swagger/OpenAPI** docs with springdoc
- Store conversion **history** in a database
- Add **rate limiting** with Bucket4j

## License

MIT — use it, learn from it, build on it.
