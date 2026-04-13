Day 14 - Most developers never touch Kotlin until Android. I built a full REST API with it instead.


🚀TechFromZero Series - KotlinFromZero


This isn't a Hello World. It's a real layered REST API with caching:
📐 Client → Controller (@RestController) → Service (@Cacheable) → ExchangeRate API → JSON


🔗 The full code (with step-by-step commits you can follow):
https://github.com/dev48v/kotlin-from-zero


🧱 What I built (step by step):

1️⃣ Project scaffold — Spring Boot + Kotlin + Gradle (Spring Initializr)

2️⃣ Data classes — Kotlin's data class with auto equals/hashCode/toString

3️⃣ Configuration — RestTemplate bean + Caffeine cache (1hr TTL)

4️⃣ Service layer — @Cacheable exchange rate lookup + conversion math

5️⃣ REST controller — /api/rates, /api/convert with @PathVariable + @RequestParam

6️⃣ Error handling — custom exceptions + @RestControllerAdvice → clean JSON errors

7️⃣ Batch conversion — convert to EUR, GBP, INR, JPY in one request with .map {}

8️⃣ Documentation — README with architecture, API docs, and Kotlin features table


💡 Every file has detailed comments explaining WHY, not just what. Written for any beginner who wants to learn Kotlin + Spring Boot by reading real code — with full clarity on each step.

No API key needed. The app calls the free ExchangeRate API (160+ currencies) with Caffeine caching so you don't hammer the upstream. RestTemplate with 5-second timeouts and a global exception handler that returns clean JSON instead of stack traces.

👉 If you're a beginner learning Kotlin, clone it and read the commits one by one. Each commit = one concept. Each file = one lesson. Built from scratch, so nothing is hidden.

🔥 This is Day 14 of a 50-day series. A new technology every day. Follow along!

🌐 See all days: https://dev48v.infy.uk/techfromzero.php

#TechFromZero #Day14 #Kotlin #SpringBoot #REST #LearnByDoing #OpenSource #BeginnerGuide #100DaysOfCode #CodingFromScratch #JVM #BackendDevelopment
