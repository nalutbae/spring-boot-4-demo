package com.nalutbae.demo.domain.repository;

import com.nalutbae.demo.domain.entity.Artist;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 아티스트 리포지토리.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>QuerydslPredicateExecutor 제거 — OpenFeign QueryDSL 6.x와 Spring Data의
 *       SimpleEntityPathResolver가 호환되지 않아 ClassNotFoundException 발생</li>
 *   <li>동적 쿼리 메서드(searchByName 등)는 ArtistRepositoryCustom 인터페이스와
 *       ArtistRepositoryImpl 구현체에서 QueryDSL Q-타입을 사용한다</li>
 *   <li>Q-타입은 사용자 정의 리포지토리(Impl)에서만 참조하여
 *       컴파일 순서 문제를 해결</li>
 * </ul>
 *
 * <p>Boot 3 비교 포인트:
 * <ul>
 *   <li>Boot 3에서는 com.querydsl:querydsl-jpa:5.x + :jakarta classifier 사용</li>
 *   <li>Boot 4에서는 io.github.openfeign.querydsl:6.x 사용 (패키지 변경)</li>
 *   <li>QuerydslPredicateExecutor는 com.querydsl 패키지의 Q-타입을 기대하므로
 *       OpenFeign 포크와 호환되지 않음 — Custom Repository로 대체</li>
 * </ul>
 */
public interface ArtistRepository extends JpaRepository<Artist, Long>, ArtistRepositoryCustom {
}