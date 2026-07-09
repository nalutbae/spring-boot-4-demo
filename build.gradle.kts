// Spring Boot 4 데모 프로젝트 - Gradle Kotlin DSL 빌드 설정

plugins {
    id("org.springframework.boot") version "4.0.7"
    id("io.spring.dependency-management") version "1.1.7"
    java
}

group = "com.nalutbae"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        // Boot 4: Java 21 기본 요구사항 (Boot 3은 Java 17)
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
    // Spring Boot 4 마일스톤/스냅샷 저장소
    maven { url = uri("https://repo.spring.io/milestone") }
}

dependencies {
    // ─── Spring Boot 4 모듈화된 스타터 ─────────────────────────────────
    // Boot 3 비교 포인트: 개별 모듈로 분리되어 불필요한 의존성이 줄어듦
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-client")

    // Spring Boot 4: Resilience가 코어에 내장됨 (Boot 3에서는 spring-retry 별도 의존성 필요)
    // @Retryable, @ConcurrencyLimit을 별도 의존성 없이 사용 가능
    // @EnableResilientMethods로 활성화

    // ─── QueryDSL (Jakarta EE 11 호환) ────────────────────────────────
    // Boot 3에서는 com.querydsl:5.x + :jakarta classifier 필요했으나,
    // Boot 4 / Jakarta EE 11에서는 OpenFeign 6.x를 사용해야 함
    implementation("io.github.openfeign.querydsl:querydsl-jpa:6.11")
    implementation("io.github.openfeign.querydsl:querydsl-core:6.11")
    annotationProcessor("io.github.openfeign.querydsl:querydsl-apt:6.11:jpa")
    annotationProcessor("jakarta.persistence:jakarta.persistence-api")

    // ─── JSpecify Null Safety (Spring Boot 4 포트폴리오 표준) ──────────
    // Boot 3에서는 javax.annotation/JSR-305 혼용, Boot 4에서는 JSpecify로 통일
    implementation("org.jspecify:jspecify:1.0.0")

    // ─── JetBrains annotations (QueryDSL core 경고 해결) ──────────────
    compileOnly("org.jetbrains:annotations:26.0.2")

    // ─── OpenAPI + Scalar API 문서 ─────────────────────────────────────
    // Boot 4에서는 springdoc 3.0.x 호환 (Jackson 3 지원)
    // Boot 3에서는 springdoc 2.x + Swagger UI가 기본이었으나,
    // Boot 4 데모에서는 더 현대적인 Scalar UI 사용
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-api:3.0.3")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-scalar:3.0.3")

    // ─── Database ──────────────────────────────────────────────────────
    // H2: Dev 프로파일 (메모리 DB)
    runtimeOnly("com.h2database:h2")
    // PostgreSQL: Production 프로파일
    runtimeOnly("org.postgresql:postgresql")

    // ─── Lombok ────────────────────────────────────────────────────────
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    // ─── 테스트 ────────────────────────────────────────────────────────
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.security:spring-security-test")

    // Spring Boot 4: RestTestClient (Boot 3의 MockMvc/WebTestClient 대체)
    // 가벼운 단위 테스트부터 E2E 테스트까지 일관된 API 제공
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
}

// QueryDSL Q-type 생성 디렉토리 설정
val querydslGeneratedDir = layout.buildDirectory.dir("generated/querydsl").get().asFile

sourceSets {
    main {
        java {
            srcDir(querydslGeneratedDir)
        }
    }
}

tasks.withType<JavaCompile> {
    // QueryDSL Q-type 생성 경로 지정
    options.generatedSourceOutputDirectory.set(file(querydslGeneratedDir))
    options.compilerArgs.addAll(listOf(
        "-parameters",
        // JSpecify null 검증 컴파일러 옵션
        "-Xlint:all"
    ))
}

tasks.withType<Test> {
    useJUnitPlatform()
}