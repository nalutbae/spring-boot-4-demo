package com.nalutbae.demo.domain.repository;

import com.nalutbae.demo.domain.entity.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 곡 커스텀 리포지토리 인터페이스.
 * QueryDSL 동적 쿼리 메서드를 정의한다.
 */
public interface SongRepositoryCustom {

    /** 앨범 ID로 곡 목록 조회 (페이징) */
    Page<Song> findByAlbumId(Long albumId, Pageable pageable);

    /** 제목으로 곡 검색 (페이징) */
    Page<Song> searchByTitle(String keyword, Pageable pageable);
}