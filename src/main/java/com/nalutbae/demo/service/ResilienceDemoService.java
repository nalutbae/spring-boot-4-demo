package com.nalutbae.demo.service;

import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Resilience 데모 서비스.
 *
 * <h2>Spring Boot 4 특징: 코어에 내장된 Resilience 기능</h2>
 *
 * <h3>@Retryable</h3>
 * <p>Boot 3에서는 spring-retry 별도 의존성 + @EnableRetry 필요.
 * Boot 4(Spring Framework 7)에서는 @Retryable이 코어에 내장되어
 * 별도 의존성 없이 사용 가능.
 *
 * <h3>@ConcurrencyLimit</h3>
 * <p>Boot 4의 완전히 새로운 기능. Virtual Threads 환경에서
 * 스레드 풀 제한 없이도 동시성 제어 가능.
 * <ul>
 *   <li>ThrottlePolicy.BLOCK — 제한 초과 시 대기 (순서 보장)</li>
 *   <li>ThrottlePolicy.REJECT — 제한 초과 시 즉시 예외 발생</li>
 * </ul>
 */
@Service
public class ResilienceDemoService {

    private final AtomicInteger retryCount = new AtomicInteger(0);

    /**
     * @Retryable 데모.
     *
     * <p>Boot 4에서 @EnableResilientMethods로 활성화하면
     * 별도 의존성 없이 사용 가능.
     * Boot 3에서는 spring-retry 의존성 + @EnableRetry 필요.
     *
     * <p>이 메서드는 최대 3회 재시도하며, 지수 백오프를 적용.
     */
    @Retryable(
        includes = {IllegalStateException.class},
        maxRetries = 3,
        delayString = "100ms",
        multiplier = 2
    )
    public String retryableOperation(String input) {
        int count = retryCount.incrementAndGet();
        if (count <= 2) {
            // 처음 2번은 실패 → 재시도 발생
            throw new IllegalStateException("일시적 오류 (시도 #" + count + ")");
        }
        // 3번째 시도에서 성공
        return "성공: " + input + " (시도 #" + count + ")";
    }

    /**
     * @ConcurrencyLimit 데모 (BLOCK 정책).
     *
     * <p>최대 5개의 동시 호출만 허용. 초과 시 대기.
     * Virtual Threads 환경에서 과부하 방지에 유용.
     */
    @ConcurrencyLimit(limit = 5, policy = ConcurrencyLimit.ThrottlePolicy.BLOCK)
    public String concurrencyLimitedBlock(String input) {
        return "처리 완료 (BLOCK): " + input;
    }

    /**
     * @ConcurrencyLimit 데모 (REJECT 정책).
     *
     * <p>최대 3개의 동시 호출만 허용. 초과 시 즉시 예외 발생.
     * 빠른 실패(fail-fast)가 필요한 경우에 적합.
     */
    @ConcurrencyLimit(limit = 3, policy = ConcurrencyLimit.ThrottlePolicy.REJECT)
    public String concurrencyLimitedReject(String input) {
        return "처리 완료 (REJECT): " + input;
    }

    /** 테스트용 카운터 초기화 */
    public void resetRetryCount() {
        retryCount.set(0);
    }
}