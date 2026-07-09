package com.nalutbae.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 4 데모 애플리케이션 진입점.
 *
 * <p>Boot 3 비교 포인트:
 * <ul>
 *   <li>Spring Framework 7 기반 (Boot 3은 Framework 6)</li>
 *   <li>Jakarta EE 11 (Boot 3은 Jakarta EE 10)</li>
 *   <li>JSpecify @NonNull/@Nullable (Boot 3은 org.springframework.lang)</li>
 *   <li>모듈화된 스타터 (Boot 3은 통합 스타터)</li>
 * </ul>
 */
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}