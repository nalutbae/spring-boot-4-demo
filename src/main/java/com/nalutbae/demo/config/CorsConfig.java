package com.nalutbae.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS 설정.
 *
 * <p>개발 환경에서 프론트엔드(Swagger/Scalar UI 등)의 API 접근을 허용.
 * 운영 환경에서는 구체적인 도메인으로 제한해야 함.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000", "http://localhost:8080")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("X-API-Version")  // Boot 4: API 버전 헤더 노출
                .maxAge(3600);
    }
}