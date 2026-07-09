package com.nalutbae.demo.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 보안 설정.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>Spring Security 7 기반 (Boot 3은 Security 6)</li>
 *   <li>CSRF 보호가 API 엔드포인트에도 기본 활성화 (Boot 3에서는 폼 기반만)</li>
 *   <li>authorizeRequests() 제거 → authorizeHttpRequests() 전용</li>
 *   <li>OAuth2 클라이언트 설정은 연동 준비만 (구글/깃허브)</li>
 * </ul>
 *
 * <p>이 데모에서는:
 * <ul>
 *   <li>API 문서(Scalar, OpenAPI)와 H2 콘솔 접근 허용</li>
 *   <li>나머지 API는 인증 없이 접근 가능 (데모 목적)</li>
 *   <li>OAuth2 로그인은 spring.security.oauth2.client.registration.* 속성이 있을 때만 활성화</li>
 * </ul>
 *
 * <p>ConditionalOnProperty 조건:
 * <ul>
 *   <li>matchIfMissing=true (기본): OAuth2 설정이 없으면 이 빈이 활성화 — 모든 요청 허용</li>
 *   <li>OAuth2 설정이 있으면 이 빈은 비활성화되고 oauth2SecurityFilterChain이 대신 활성화됨</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * 기본 보안 필터 체인.
     * OAuth2 로그인이 설정되지 않은 경우 (데모/개발/테스트 환경).
     *
     * <p>ConditionalOnProperty 조건:
     * - spring.security.oauth2.client.registration.google.client-id 속성이 없으면 활성화 (matchIfMissing=true)
     * - 속성이 있으면 이 빈은 비활성화되고 oauth2SecurityFilterChain이 대신 활성화됨
     */
    @Bean
    @ConditionalOnProperty(
        prefix = "spring.security.oauth2.client.registration",
        name = "google.client-id",
        matchIfMissing = true  // 속성이 없으면 이 빈이 활성화됨 (기본)
    )
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF: API 서버용이므로 비활성화 (REST API는 상태 없음)
            // Boot 4에서는 CSRF가 API 엔드포인트에도 기본 활성화되므로 명시적 비활성화
            .csrf(AbstractHttpConfigurer::disable)

            // H2 콘솔: 프레임 옵션 비활성화 (H2 콘솔은 iframe 사용)
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()))

            // URL 권한 설정
            // Boot 4: authorizeHttpRequests()만 사용 (authorizeRequests() 제거됨)
            .authorizeHttpRequests(auth -> auth
                // API 문서 접근 허용
                .requestMatchers(
                    "/api/docs/**",
                    "/api/docs/openapi",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()
                // H2 콘솔 접근 허용 (dev 프로파일)
                .requestMatchers("/h2-console/**").permitAll()
                // Actuator 접근 허용
                .requestMatchers("/actuator/**").permitAll()
                // 모든 API 엔드포인트 접근 허용 (데모 목적)
                .requestMatchers("/api/**").permitAll()
                // 나머지 요청도 허용
                .anyRequest().permitAll()
            );

        return http.build();
    }

    /**
     * OAuth2 로그인이 설정된 경우의 보안 필터 체인.
     * spring.security.oauth2.client.registration.google.client-id 속성이 있을 때 활성화.
     *
     * <p>Boot 4에서는 OAuth2 클라이언트 설정 속성이 재구성됨.
     * Google/GitHub 로그인을 사용하려면 application.yaml에 다음 설정 필요:
     * <pre>
     * spring.security.oauth2.client.registration.google.client-id=...
     * spring.security.oauth2.client.registration.google.client-secret=...
     * </pre>
     */
    @Bean
    @ConditionalOnProperty(
        prefix = "spring.security.oauth2.client.registration",
        name = "google.client-id"
    )
    public SecurityFilterChain oauth2SecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/docs/**",
                    "/api/docs/openapi",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/api/**").permitAll()
                .anyRequest().permitAll()
            )
            // OAuth2 로그인 — 구글/깃허브 연동
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .defaultSuccessUrl("/api/artists", true)
            );

        return http.build();
    }
}