package com.nalutbae.demo.config;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * QueryDSL 설정.
 *
 * <h2>Spring Boot 4 특징: OpenFeign QueryDSL 6.x</h2>
 *
 * <p>Boot 3에서는 com.querydsl:querydsl-jpa:5.x + :jakarta classifier를 사용했으나,
 * Boot 4 (Jakarta EE 11)에서는 io.github.openfeign.querydsl:6.x를 사용해야 한다.
 *
 * <p>JPAQueryFactory 빈을 등록하여 Repository 구현체에서 의존성 주입으로 사용 가능.
 * 이렇게 하면 각 RepositoryImpl에서 EntityManager를 직접 주입받지 않아도 된다.
 */
@Configuration
public class QueryDslConfig {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * QueryDSL JPAQueryFactory 빈 등록.
     * 모든 RepositoryImpl에서 이 빈을 주입받아 동적 쿼리를 생성한다.
     */
    @Bean
    public JPAQueryFactory jpaQueryFactory() {
        return new JPAQueryFactory(entityManager);
    }
}