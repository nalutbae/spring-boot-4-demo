# Spring Boot 4 데모 애플리케이션

Spring Boot 4(Spring Framework 7)의 핵심 기능을 Boot 3과 비교하여 보여주는 관계형 CRUD 데모.

## Spring Boot 4 핵심 특징

### 1. API 버전관리 (`@GetMapping version` 속성 + `ApiVersionConfigurer`)

**Boot 3:** URI 버전관리(`/v1/`, `/v2/`)를 수동으로 구현하거나 서드파티 라이브러리 사용

**Boot 4:** Spring Framework 7에 내장된 버전관리 사용

```java
// ApiVersionConfig.java
@Configuration
public class ApiVersionConfig implements WebMvcConfigurer {
    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer.useRequestHeader("X-API-Version")
                .setDefaultVersion("1")
                .addSupportedVersions("1", "2");
    }
}

// ArtistController.java — 버전별 엔드포인트
@GetMapping(version = "1")   // X-API-Version: 1 (기본)
@GetMapping(version = "2")   // X-API-Version: 2
```

**테스트:**
```bash
# V1 (기본)
curl http://localhost:8080/api/artists

# V2 (명시적 헤더)
curl -H "X-API-Version: 2" http://localhost:8080/api/artists
```

### 2. `@Retryable` + `@ConcurrencyLimit` (Core Resilience)

**Boot 3:** spring-retry 별도 의존성 + `@EnableRetry` 필요

**Boot 4:** Spring Framework 7 코어에 내장, `@EnableResilientMethods`로 활성화

```java
@EnableResilientMethods  // Boot 4에서는 @EnableRetry 불필요
@Configuration
public class ResilienceConfig {}

// @Retryable — 별도 의존성 없이 내장
@Retryable(includes = {IllegalStateException.class}, maxRetries = 3, delayString = "100ms")
public String retryableOperation(String input) { ... }

// @ConcurrencyLimit — Boot 4 완전히 새로운 기능
@ConcurrencyLimit(limit = 5, policy = ThrottlePolicy.BLOCK)   // 대기
@ConcurrencyLimit(limit = 3, policy = ThrottlePolicy.REJECT)   // 즉시 거부
```

### 3. `@EnableResilientMethods`

`@Retryable`과 `@ConcurrencyLimit`을 모두 활성화하는 단일 애노테이션. Boot 3의 `@EnableRetry` 대체.

### 4. JSpecify Null Safety (`org.jspecify.annotations`)

**Boot 3:** `org.springframework.lang.@Nullable` 혼용

**Boot 4:** `org.jspecify.annotations.@NonNull` / `@Nullable` 표준

```java
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@NonNull @Column(nullable = false)
private String name;

@Nullable
private String bio;
```

### 5. RestTestClient (Controller 테스트)

**Boot 3:** MockMvc / WebTestClient

**Boot 4:** RestTestClient — 4가지 바인딩 전략 제공

```java
// 가장 가벼운 단위 테스트 (Spring 컨텍스트 없음)
RestTestClient.bindToController(new MyController()).build();

// MockMvc 기반 (Spring MVC 필터 포함)
RestTestClient.bindTo(mockMvc).build();

// 전체 컨텍스트
RestTestClient.bindToApplicationContext(context).build();

// E2E (실제 서버)
RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
```

### 6. 모듈화된 Auto-Configuration

Boot 3의 통합 스타터가 개별 모듈로 세분화. 불필요한 의존성 감소.

### 7. Virtual Threads (`spring.threads.virtual.enabled=true`)

**Boot 3:** 실험적(experimental) 기능

**Boot 4:** Java 21+에서 권장 스레딩 모델, Tomcat/Jetty 핸들러가 가상 스레드 사용

### 8. Jackson 3

**Boot 3:** Jackson 2 기본

**Boot 4:** Jackson 3 기본 (Jackson 2 호환 모듈 제공)

### 9. Jakarta EE 11

**Boot 3:** Jakarta EE 10 (`jakarta.persistence` 3.1)

**Boot 4:** Jakarta EE 11 (`jakarta.persistence` 3.2, Servlet 6.1)

---

## 프로젝트 구조

```
spring-boot-4-demo/
├── build.gradle.kts              # Gradle Kotlin DSL (Boot 4.0.7)
├── settings.gradle.kts
├── src/main/java/com/nalutbae/demo/
│   ├── DemoApplication.java      # 진입점
│   ├── config/
│   │   ├── ApiVersionConfig.java  # Boot 4: API 버전관리 설정
│   │   ├── ResilienceConfig.java  # Boot 4: @EnableResilientMethods
│   │   ├── SecurityConfig.java    # Security 7 (OAuth2 연동 준비)
│   │   ├── OpenApiConfig.java     # Scalar API 문서
│   │   └── CorsConfig.java
│   ├── domain/
│   │   ├── entity/               # JPA 엔티티 (JSpecify @NonNull)
│   │   │   ├── Artist.java
│   │   │   ├── Album.java
│   │   │   └── Song.java
│   │   └── repository/           # QueryDSL 리포지토리 (@Query 금지)
│   │       ├── ArtistRepository.java
│   │       ├── AlbumRepository.java
│   │       └── SongRepository.java
│   ├── service/                  # 비즈니스 로직
│   │   ├── ArtistService.java
│   │   ├── AlbumService.java
│   │   ├── SongService.java
│   │   └── ResilienceDemoService.java  # @Retryable, @ConcurrencyLimit 데모
│   ├── controller/               # REST API (API 버전관리 포함)
│   │   ├── ArtistController.java
│   │   ├── AlbumController.java
│   │   ├── SongController.java
│   │   └── ResilienceDemoController.java
│   ├── dto/                      # DTO (JSpecify @NonNull/@Nullable)
│   └── exception/                # 전역 예외 처리 (RFC 7807 ProblemDetail)
├── src/main/resources/
│   ├── application.yaml          # 공통 설정 (Virtual Threads, API 버전관리)
│   ├── application-dev.yaml      # H2 메모리 DB
│   └── application-prod.yaml     # PostgreSQL
└── src/test/java/com/nalutbae/demo/
    ├── DemoApplicationTest.java
    ├── controller/
    │   └── ArtistControllerTest.java   # RestTestClient 데모
    └── service/
        └── ArtistServiceTest.java
```

## 실행 방법

```bash
# 개발 모드 (H2 메모리 DB)
./gradlew bootRun

# 특정 프로파일
./gradlew bootRun --args='--spring.profiles.active=dev'

# 프로덕션 모드 (PostgreSQL 필요)
./gradlew bootRun --args='--spring.profiles.active=prod'
```

## API 엔드포인트

| 메서드 | URL | 설명 |
|--------|-----|------|
| GET | `/api/artists` | 아티스트 목록 (페이징) |
| GET | `/api/artists/{id}` | 아티스트 상세 |
| GET | `/api/artists/search?keyword=...` | 아티스트 검색 |
| POST | `/api/artists` | 아티스트 생성 |
| PUT | `/api/artists/{id}` | 아티스트 수정 |
| DELETE | `/api/artists/{id}` | 아티스트 삭제 |
| GET | `/api/albums` | 앨범 목록 |
| GET | `/api/albums/{id}` | 앨범 상세 |
| GET | `/api/albums/by-artist/{artistId}` | 아티스트별 앨범 |
| GET | `/api/songs` | 곡 목록 |
| GET | `/api/songs/{id}` | 곡 상세 |
| GET | `/api/songs/by-album/{albumId}` | 앨범별 곡 |
| GET | `/api/demo/retry` | @Retryable 데모 |
| GET | `/api/demo/concurrency/block` | @ConcurrencyLimit(BLOCK) 데모 |
| GET | `/api/demo/concurrency/reject` | @ConcurrencyLimit(REJECT) 데모 |

## API 버전관리 사용법

```bash
# V1 (기본, 헤더 없이)
curl http://localhost:8080/api/artists

# V2 (명시적 헤더)
curl -H "X-API-Version: 2" http://localhost:8080/api/artists
```

## API 문서

- **Scalar UI:** http://localhost:8080/api/docs
- **OpenAPI JSON:** http://localhost:8080/api/docs/openapi
- **H2 콘솔:** http://localhost:8080/h2-console (dev 프로파일)

## 테스트

```bash
# 전체 테스트 실행
./gradlew test

# 특정 테스트만 실행
./gradlew test --tests "controller.com.nalutbae.demo.ArtistControllerTest"
```

## 기술 스택

| 기술 | 버전 | Boot 3과의 차이 |
|------|------|-----------------|
| Spring Boot | 4.0.7 | — |
| Spring Framework | 7.0.x | Boot 3은 6.x |
| Java | 21+ | Boot 3도 17+ 지원, Boot 4는 21 권장 |
| Jakarta EE | 11 | Boot 3은 10 |
| QueryDSL | 6.11 (OpenFeign) | Boot 3은 5.x + :jakarta classifier |
| JSpecify | 1.0.0 | Boot 3은 org.springframework.lang |
| H2 | (Boot 관리) | 동일 |
| PostgreSQL | (Boot 관리) | 동일 |
| Lombok | (Boot 관리) | 동일 |
| Scalar | (springdoc-openapi 2.8) | Boot 3은 주로 Swagger UI |