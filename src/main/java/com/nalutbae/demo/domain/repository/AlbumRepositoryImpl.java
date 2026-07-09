package com.nalutbae.demo.domain.repository;

import com.nalutbae.demo.domain.entity.Album;
import com.nalutbae.demo.domain.entity.QAlbum;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 앨범 커스텀 리포지토리 구현체.
 * QueryDSL 6.x (OpenFeign 포크)를 사용한 동적 쿼리.
 */
@Repository
@RequiredArgsConstructor
public class AlbumRepositoryImpl implements AlbumRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Album> findByArtistId(Long artistId, Pageable pageable) {
        QAlbum album = QAlbum.album;

        List<Album> content = queryFactory
                .selectFrom(album)
                .where(album.artist.id.eq(artistId))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(album.count())
                .from(album)
                .where(album.artist.id.eq(artistId))
                .fetchOne();

        return new PageImpl<>(content, pageable, total != null ? total : 0L);
    }

    @Override
    public Page<Album> searchByTitle(String keyword, Pageable pageable) {
        QAlbum album = QAlbum.album;

        List<Album> content = queryFactory
                .selectFrom(album)
                .where(album.title.containsIgnoreCase(keyword))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(album.count())
                .from(album)
                .where(album.title.containsIgnoreCase(keyword))
                .fetchOne();

        return new PageImpl<>(content, pageable, total != null ? total : 0L);
    }
}