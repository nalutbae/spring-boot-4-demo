package com.nalutbae.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI / Scalar API 문서 설정.
 *
 * <p>Spring Boot 4 데모에서는 Swagger UI 대신 Scalar(https://scalar.com)를 사용.
 * Boot 3에서는 springdoc-openapi-starter-webmvc-ui(Swagger UI)가 기본이었으나,
 * Boot 4 데모에서는 더 현대적인 UI인 Scalar를 선택.
 *
 * <p>의존성:
 * <ul>
 *   <li>springdoc-openapi-starter-webmvc-api: OpenAPI 스펙 생성</li>
 *   <li>springdoc-openapi-starter-webmvc-scalar: Scalar UI</li>
 * </ul>
 *
 * <p>접속: http://localhost:8080/api/docs
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Spring Boot 4 Demo API")
                        .description(
                            "Spring Boot 4 데모 애플리케이션 — Boot 3과의 차이점을 보여주는 " +
                            "관계형 CRUD API입니다.\n\n" +
                            "## Spring Boot 4 핵심 특징\n" +
                            "1. **API 버전관리** (@GetMapping version 속성 + X-API-Version 헤더)\n" +
                            "2. **@Retryable + @ConcurrencyLimit** (spring-retry 의존성 없이 내장)\n" +
                            "3. **@EnableResilientMethods** (Resilience 어노테이션 활성화)\n" +
                            "4. **JSpecify Null Safety** (@NonNull/@Nullable 표준)\n" +
                            "5. **RestTestClient** (MockMvc 대체)\n" +
                            "6. **모듈화된 Auto-Configuration** (세분화된 스타터)\n" +
                            "7. **Virtual Threads** (spring.threads.virtual.enabled=true)\n" +
                            "8. **Jackson 3** (기본 JSON 처리)\n" +
                            "9. **Jakarta EE 11** (Servlet 6.1, JPA 3.2)\n"
                        )
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("DIGIMED")
                                .url("https://nalutbae.example.com")))
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort)
                                .description("로컬 개발 서버")
                ));
    }
}