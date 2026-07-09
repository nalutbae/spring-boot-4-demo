package com.nalutbae.demo.service;

import com.nalutbae.demo.domain.entity.Album;
import com.nalutbae.demo.domain.entity.Artist;
import com.nalutbae.demo.domain.repository.ArtistRepository;
import com.nalutbae.demo.dto.AlbumDto;
import com.nalutbae.demo.dto.ArtistDto;
import com.nalutbae.demo.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * 아티스트 서비스.
 *
 * <p>Controller → Service → Repository 레이어 아키텍처에서
 * 비즈니스 로직을 담당한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistService {

    private final ArtistRepository artistRepository;

    /** 아티스트 전체 조회 (페이징) */
    public Page<ArtistDto.Summary> findAll(Pageable pageable) {
        return artistRepository.findAll(pageable)
                .map(this::toSummary);
    }

    /** 아티스트 상세 조회 */
    public ArtistDto.Response findById(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Artist", id));
        return toResponse(artist);
    }

    /** 이름으로 아티스트 검색 (페이징) — QueryDSL 사용, @Query 금지 */
    public Page<ArtistDto.Summary> searchByName(String keyword, Pageable pageable) {
        return artistRepository.searchByName(keyword, pageable)
                .map(this::toSummary);
    }

    /** 아티스트 생성 */
    @Transactional
    public ArtistDto.Response create(ArtistDto.Request request) {
        Artist artist = Artist.builder()
                .name(request.getName())
                .bio(request.getBio())
                .country(request.getCountry())
                .build();
        Artist saved = artistRepository.save(artist);
        return toResponse(saved);
    }

    /** 아티스트 수정 */
    @Transactional
    public ArtistDto.Response update(Long id, ArtistDto.Request request) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Artist", id));
        artist.setName(request.getName());
        artist.setBio(request.getBio());
        artist.setCountry(request.getCountry());
        return toResponse(artist);
    }

    /** 아티스트 삭제 */
    @Transactional
    public void delete(Long id) {
        if (!artistRepository.existsById(id)) {
            throw new EntityNotFoundException("Artist", id);
        }
        artistRepository.deleteById(id);
    }

    /** 아티스트 V2 상세 조회 — 확장 필드 포함 */
    public ArtistDto.ResponseV2 findByIdV2(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Artist", id));
        return toResponseV2(artist);
    }

    // ─── 변환 메서드 ──────────────────────────────────────────────

    private ArtistDto.ResponseV2 toResponseV2(Artist artist) {
        return ArtistDto.ResponseV2.builder()
                .id(artist.getId())
                .name(artist.getName())
                .bio(artist.getBio())
                .country(artist.getCountry())
                .albumCount(artist.getAlbums().size())
                .recentAlbumTitle(artist.getAlbums().stream()
                        .max(Comparator.comparingInt(a -> a.getReleaseYear() != null ? a.getReleaseYear() : 0))
                        .map(Album::getTitle)
                        .orElse(null))
                .albums(artist.getAlbums().stream()
                        .map(album -> AlbumDto.Summary.builder()
                                .id(album.getId())
                                .title(album.getTitle())
                                .releaseYear(album.getReleaseYear())
                                .genre(album.getGenre())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    private ArtistDto.Response toResponse(Artist artist) {
        return ArtistDto.Response.builder()
                .id(artist.getId())
                .name(artist.getName())
                .bio(artist.getBio())
                .country(artist.getCountry())
                .albums(artist.getAlbums().stream()
                        .map(album -> AlbumDto.Summary.builder()
                                .id(album.getId())
                                .title(album.getTitle())
                                .releaseYear(album.getReleaseYear())
                                .genre(album.getGenre())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    private ArtistDto.Summary toSummary(Artist artist) {
        return ArtistDto.Summary.builder()
                .id(artist.getId())
                .name(artist.getName())
                .country(artist.getCountry())
                .build();
    }
}