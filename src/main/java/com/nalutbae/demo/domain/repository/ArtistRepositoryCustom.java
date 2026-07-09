package com.nalutbae.demo.domain.repository;

import com.nalutbae.demo.domain.entity.Artist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 아티스트 커스텀 리포지토리 인터페이스.
 *
 * <p>QueryDSL Q-타입을 사용하는 동적 쿼리 메서드를 정의한다.
 * 실제 구현은 ArtistRepositoryImpl에서 Q-타입을 참조한다.
 * 이렇게 분리하면 Q-타입 생성 시점과 무관하게 인터페이스 컴파일이 가능하다.
 */
public interface ArtistRepositoryCustom {

    /**
     * QueryDSL 전용: 이름으로 아티스트 검색 (페이징).
     * @Query 애노테이션 없이 QueryDSL로 동적 조건 생성.
     */
    Page<Artist> searchByName(String keyword, Pageable pageable);
}