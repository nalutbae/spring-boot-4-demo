package com.nalutbae.demo.domain.repository;

import com.nalutbae.demo.domain.entity.Artist;
import com.nalutbae.demo.domain.entity.QArtist;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 아티스트 커스텀 리포지토리 구현체.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>QueryDSL 6.x (OpenFeign 포크) 사용 — com.querydsl 패키지</li>
 *   <li>Boot 3에서는 com.querydsl:querydsl-jpa:5.x + :jakarta classifier 필요</li>
 *   <li>JPAQueryFactory 빈 주입 — QueryDslConfig에서 등록</li>
 *   <li>Q-타입은 annotationProcessor가 자동 생성하므로
 *       이 Impl 클래스에서만 직접 참조한다</li>
 * </ul>
 */
@Repository
@RequiredArgsConstructor
public class ArtistRepositoryImpl implements ArtistRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Artist> searchByName(String keyword, Pageable pageable) {
        QArtist artist = QArtist.artist;

        List<Artist> content = queryFactory
                .selectFrom(artist)
                .where(artist.name.containsIgnoreCase(keyword))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(artist.count())
                .from(artist)
                .where(artist.name.containsIgnoreCase(keyword))
                .fetchOne();

        return new PageImpl<>(content, pageable, total != null ? total : 0L);
    }
}