package com.nalutbae.demo.controller;

import com.nalutbae.demo.service.ResilienceDemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Resilience 데모 컨트롤러.
 *
 * <p>Spring Boot 4의 @Retryable과 @ConcurrencyLimit을 실제로 테스트할 수 있는 엔드포인트.
 *
 * <h3>테스트 방법:</h3>
 * <pre>
 * # @Retryable 테스트 — 처음 2번 실패 후 3번째 성공
 * curl http://localhost:8080/api/demo/retry?input=test
 *
 * # @ConcurrencyLimit (BLOCK) 테스트 — 최대 5 동시 요청
 * curl http://localhost:8080/api/demo/concurrency/block?input=test
 *
 * # @ConcurrencyLimit (REJECT) 테스트 — 최대 3 동시 요청
 * curl http://localhost:8080/api/demo/concurrency/reject?input=test
 * </pre>
 */
@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class ResilienceDemoController {

    private final ResilienceDemoService resilienceDemoService;

    /**
     * @Retryable 데모.
     * 처음 2번 호출은 실패하고 3번째에서 성공한다.
     * Spring Framework 7의 내장 재시도 기능을 보여준다.
     */
    @GetMapping("/retry")
    public ResponseEntity<String> retryDemo(@RequestParam(defaultValue = "hello") String input) {
        String result = resilienceDemoService.retryableOperation(input);
        return ResponseEntity.ok(result);
    }

    /**
     * @ConcurrencyLimit (BLOCK) 데모.
     * 최대 5개의 동시 호출을 허용하고, 초과 시 대기한다.
     * Virtual Threads 환경에서 유용한 패턴.
     */
    @GetMapping("/concurrency/block")
    public ResponseEntity<String> concurrencyBlockDemo(
            @RequestParam(defaultValue = "hello") String input) {
        String result = resilienceDemoService.concurrencyLimitedBlock(input);
        return ResponseEntity.ok(result);
    }

    /**
     * @ConcurrencyLimit (REJECT) 데모.
     * 최대 3개의 동시 호출을 허용하고, 초과 시 즉시 예외를 발생시킨다.
     * 빠른 실패(fail-fast) 패턴.
     */
    @GetMapping("/concurrency/reject")
    public ResponseEntity<String> concurrencyRejectDemo(
            @RequestParam(defaultValue = "hello") String input) {
        String result = resilienceDemoService.concurrencyLimitedReject(input);
        return ResponseEntity.ok(result);
    }

    /** 재시도 카운터 초기화 (테스트용) */
    @PostMapping("/retry/reset")
    public ResponseEntity<Void> resetRetry() {
        resilienceDemoService.resetRetryCount();
        return ResponseEntity.noContent().build();
    }
}