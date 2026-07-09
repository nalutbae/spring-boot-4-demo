package com.nalutbae.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;

/**
 * API 버전관리 설정.
 *
 * <h2>Spring Boot 4 특징: 내장 API 버전관리</h2>
 *
 * <p>Boot 3에서는 API 버전관리를 위해 다음 방법을 사용해야 했다:
 * <ul>
 *   <li>URI 접두사: /v1/artists, /v2/artists (수동 컨트롤러 분리)</li>
 *   <li>커스텀 헤더 파싱: 필터/인터셉터로 직접 구현</li>
 *   <li>Springfox/Swagger 커스텀 그룹핑</li>
 * </ul>
 *
 * <p>Boot 4(Spring Framework 7)에서는:
 * <ul>
 *   <li>@GetMapping version 속성으로 버전 지정</li>
 *   <li>ApiVersionConfigurer로 버전 해석 전략 선택
 *       (해더, 쿼리 파라미터, 미디어 타입, 경로 세그먼트)</li>
 *   <li>语义 버전 비교(1.1+, 2 등) 지원</li>
 *   <li>버전 폐지(deprecation) 헤더 자동 생성 (RFC 9745/8594)</li>
 * </ul>
 *
 * <p>이 데모에서는 해더 기반(X-API-Version)을 사용하며,
 * 기본 버전은 1, 지원 버전은 1과 2이다.
 */
@Configuration
public class ApiVersionConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        // Boot 4: 해더 기반 버전 해석
        // Boot 3 비교: 이 설정이 없으면 @GetMapping의 version 속성은 무시됨
        configurer.useRequestHeader("X-API-Version")
                .setDefaultVersion("1")       // 버전 헤더가 없으면 버전 1로 간주
                .addSupportedVersions("1", "2"); // 지원하는 버전 목록
        // 미지원 버전 요청은 400 Bad Request로 응답

        // 다른 해석 전략 (참고용):
        // configurer.usePathSegment(1)          // /api/{version}/artists
        // configurer.useQueryParam("version")   // /api/artists?version=1
        // configurer.useMediaTypeParameter(     // Accept: application/json;version=1
        //     MediaType.APPLICATION_JSON, "version")
    }
}