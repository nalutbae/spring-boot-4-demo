package com.nalutbae.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;

/**
 * Resilience 설정 — Spring Boot 4의 핵심 신기능.
 *
 * <h2>Spring Boot 4 특징: Resilience가 코어에 내장</h2>
 *
 * <p>Boot 3에서는:
 * <ul>
 *   <li>@Retryable을 사용하려면 spring-retry 별도 의존성 + @EnableRetry 필요</li>
 *   <li>@ConcurrencyLimit은 존재하지 않았음 (별도 라이브러리 필요)</li>
 *   <li>Resilience4j 같은 외부 라이브러리에 의존</li>
 * </ul>
 *
 * <p>Boot 4(Spring Framework 7)에서는:
 * <ul>
 *   <li>@Retryable, @ConcurrencyLimit이 Spring Core에 내장</li>
 *   <li>@EnableResilientMethods로 활성화 (@EnableRetry 불필요)</li>
 *   <li>spring-retry 의존성 없이 사용 가능</li>
 *   <li>Programmatic RetryTemplate도 내장</li>
 * </ul>
 *
 * <h3>@Retryable 사용 예 (Service 레이어)</h3>
 * <pre>
 * &#64;Retryable(
 *     includes = {HttpServerErrorException.class},
 *     maxRetries = 3,
 *     delayString = "100ms",
 *     multiplier = 2
 * )
 * public ArtistDto.Response findById(Long id) { ... }
 * </pre>
 *
 * <h3>@ConcurrencyLimit 사용 예 (Virtual Threads 환경)</h3>
 * <pre>
 * &#64;ConcurrencyLimit(limit = 10)  // 최대 10개 동시 요청 (기본: BLOCK)
 * public Page&lt;ArtistDto.Summary&gt; findAll(Pageable pageable) { ... }
 *
 * &#64;ConcurrencyLimit(limit = 5, policy = ConcurrencyLimit.ThrottlePolicy.REJECT)
 * public void processOrder(Long orderId) { ... }
 * </pre>
 */
@Configuration
@EnableResilientMethods  // Boot 4: @Retryable, @ConcurrencyLimit 활성화
                         // Boot 3에서는 @EnableRetry 사용 (spring-retry 의존성 필요)
public class ResilienceConfig {
    // @EnableResilientMethods만으로 충분.
    // 개별 @Retryable, @ConcurrencyLimit은 서비스 메서드에 직접 적용.
    // ResilienceDemoService 참조.
}