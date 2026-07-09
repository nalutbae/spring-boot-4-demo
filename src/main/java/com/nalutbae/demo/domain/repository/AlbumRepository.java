package com.nalutbae.demo.domain.repository;

import com.nalutbae.demo.domain.entity.Album;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 앨범 리포지토리.
 *
 * <p>@Query 사용 금지 요구사항에 따라 QueryDSL로 동적 쿼리를 생성한다.
 * 동적 쿼리 메서드는 AlbumRepositoryCustom + AlbumRepositoryImpl에서 구현.
 *
 * <p>QuerydslPredicateExecutor 제거 — OpenFeign QueryDSL 6.x와 Spring Data의
 * SimpleEntityPathResolver가 호환되지 않아 ClassNotFoundException 발생.
 * 대신 AlbumRepositoryCustom에서 QueryDSL 동적 쿼리를 직접 구현.
 */
public interface AlbumRepository extends JpaRepository<Album, Long>, AlbumRepositoryCustom {
}