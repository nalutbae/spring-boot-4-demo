package com.nalutbae.demo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 애플리케이션 컨텍스트 로드 테스트.
 *
 * <p>Spring Boot 4 애플리케이션이 정상적으로 시작되는지 확인.
 * 모든 설정(Resilience, API 버전관리, Security, JPA, QueryDSL)이
 * 올바르게 로드되는지 검증.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("애플리케이션 컨텍스트 로드")
class DemoApplicationTest {

    @Test
    @DisplayName("애플리케이션 컨텍스트가 정상적으로 로드된다")
    void contextLoads() {
        // Spring Boot 4 컨텍스트 로드 테스트
        // Resilience(@EnableResilientMethods), API 버전관리(ApiVersionConfigurer),
        // Security, JPA, QueryDSL 설정이 모두 정상 로드되면 통과
    }
}