package com.nalutbae.demo.domain.repository;

import com.nalutbae.demo.domain.entity.Album;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 앨범 커스텀 리포지토리 인터페이스.
 * QueryDSL 동적 쿼리 메서드를 정의한다.
 */
public interface AlbumRepositoryCustom {

    /** 아티스트 ID로 앨범 목록 조회 (페이징) */
    Page<Album> findByArtistId(Long artistId, Pageable pageable);

    /** 제목으로 앨범 검색 (페이징) */
    Page<Album> searchByTitle(String keyword, Pageable pageable);
}