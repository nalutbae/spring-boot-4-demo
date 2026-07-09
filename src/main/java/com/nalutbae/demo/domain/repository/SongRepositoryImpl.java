package com.nalutbae.demo.domain.repository;

import com.nalutbae.demo.domain.entity.QSong;
import com.nalutbae.demo.domain.entity.Song;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 곡 커스텀 리포지토리 구현체.
 * QueryDSL 6.x (OpenFeign 포크)를 사용한 동적 쿼리.
 */
@Repository
@RequiredArgsConstructor
public class SongRepositoryImpl implements SongRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Song> findByAlbumId(Long albumId, Pageable pageable) {
        QSong song = QSong.song;

        List<Song> content = queryFactory
                .selectFrom(song)
                .where(song.album.id.eq(albumId))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(song.count())
                .from(song)
                .where(song.album.id.eq(albumId))
                .fetchOne();

        return new PageImpl<>(content, pageable, total != null ? total : 0L);
    }

    @Override
    public Page<Song> searchByTitle(String keyword, Pageable pageable) {
        QSong song = QSong.song;

        List<Song> content = queryFactory
                .selectFrom(song)
                .where(song.title.containsIgnoreCase(keyword))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(song.count())
                .from(song)
                .where(song.title.containsIgnoreCase(keyword))
                .fetchOne();

        return new PageImpl<>(content, pageable, total != null ? total : 0L);
    }
}