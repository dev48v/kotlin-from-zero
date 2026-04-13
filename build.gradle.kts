/*
 * =============================================
 * STEP 1: Build Configuration — build.gradle.kts
 * =============================================
 * Gradle build file using Kotlin DSL (.kts = Kotlin Script).
 * This defines what libraries our project needs and how to build it.
 *
 * WHY Kotlin DSL instead of Groovy?
 * Kotlin DSL gives us type-safe build scripts with IDE auto-completion.
 * Spring Initializr generates this by default for Kotlin projects.
 *
 * WHY Gradle instead of Maven?
 * Gradle is the preferred build tool for Kotlin projects. It's faster
 * (incremental builds, build cache) and Kotlin DSL feels natural.
 */

plugins {
    /* kotlin("jvm") → Kotlin compiler plugin for JVM target
     * This compiles .kt files into .class files that run on the JVM */
    kotlin("jvm") version "1.9.25"

    /* kotlin("plugin.spring") → Makes Spring annotations work with Kotlin
     * WHY? Kotlin classes are final by default, but Spring needs to create
     * proxy subclasses. This plugin automatically opens annotated classes. */
    kotlin("plugin.spring") version "1.9.25"

    /* Spring Boot plugin → adds bootRun, bootJar tasks
     * bootRun = run the app directly
     * bootJar = package as executable JAR with embedded Tomcat */
    id("org.springframework.boot") version "3.5.13"

    /* Dependency management → inherits Spring's BOM (Bill of Materials)
     * WHY? Spring manages compatible versions of all its libraries.
     * We don't need to specify versions for Spring dependencies. */
    id("io.spring.dependency-management") version "1.1.7"
}

/* Group + version → Maven coordinates (com.currencyconverter:currency-converter:0.0.1) */
group = "com.currencyconverter"
version = "0.0.1-SNAPSHOT"

/* Java toolchain → ensures JDK 17+ is used regardless of system default
 * WHY 17? It's the latest LTS version supported by Spring Boot 3.x */
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    /* Download dependencies from Maven Central (the largest Java package registry) */
    mavenCentral()
}

dependencies {
    /* spring-boot-starter-web → embedded Tomcat + Spring MVC + Jackson JSON
     * This single dependency gives us everything for REST APIs */
    implementation("org.springframework.boot:spring-boot-starter-web")

    /* spring-boot-starter-cache → Spring's caching abstraction (@Cacheable, @CacheEvict)
     * WHY? We'll cache exchange rates to avoid hitting the external API on every request */
    implementation("org.springframework.boot:spring-boot-starter-cache")

    /* jackson-module-kotlin → Jackson deserializes JSON into Kotlin data classes
     * WHY? Without this, Jackson can't handle Kotlin's non-nullable types and
     * default parameter values. This module teaches Jackson about Kotlin. */
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")

    /* kotlin-reflect → runtime reflection for Kotlin classes
     * WHY? Spring uses reflection extensively (dependency injection, annotation
     * processing). This library lets Spring introspect Kotlin classes. */
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    /* Caffeine → high-performance in-memory cache (like a smarter HashMap with TTL)
     * WHY Caffeine? It's the recommended cache provider for Spring Boot.
     * Faster than Guava Cache, supports time-based expiration, and Spring
     * auto-configures it when it's on the classpath. */
    implementation("com.github.ben-manes.caffeine:caffeine:3.1.8")

    /* Test dependencies → JUnit 5 + Spring test utilities + Kotlin test extensions */
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    compilerOptions {
        /* -Xjsr305=strict → Kotlin treats Java @Nullable annotations strictly
         * WHY? Spring annotates its API with nullability hints. This flag makes
         * Kotlin enforce them, catching null issues at compile time. */
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    /* Use JUnit 5 (Jupiter) as the test engine */
    useJUnitPlatform()
}
