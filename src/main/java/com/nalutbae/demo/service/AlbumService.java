package com.nalutbae.demo.service;

import com.nalutbae.demo.domain.entity.Album;
import com.nalutbae.demo.domain.entity.Artist;
import com.nalutbae.demo.domain.repository.AlbumRepository;
import com.nalutbae.demo.domain.repository.ArtistRepository;
import com.nalutbae.demo.dto.AlbumDto;
import com.nalutbae.demo.dto.ArtistDto;
import com.nalutbae.demo.dto.SongDto;
import com.nalutbae.demo.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * 앨범 서비스.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;

    /** 앨범 전체 조회 (페이징) */
    public Page<AlbumDto.Summary> findAll(Pageable pageable) {
        return albumRepository.findAll(pageable)
                .map(this::toSummary);
    }

    /** 앨범 상세 조회 */
    public AlbumDto.Response findById(Long id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Album", id));
        return toResponse(album);
    }

    /** 특정 아티스트의 앨범 목록 (페이징) — QueryDSL 사용 */
    public Page<AlbumDto.Summary> findByArtistId(Long artistId, Pageable pageable) {
        return albumRepository.findByArtistId(artistId, pageable)
                .map(this::toSummary);
    }

    /** 제목으로 앨범 검색 (페이징) — QueryDSL 사용, @Query 금지 */
    public Page<AlbumDto.Summary> searchByTitle(String keyword, Pageable pageable) {
        return albumRepository.searchByTitle(keyword, pageable)
                .map(this::toSummary);
    }

    /** 앨범 생성 */
    @Transactional
    public AlbumDto.Response create(AlbumDto.Request request) {
        Artist artist = artistRepository.findById(request.getArtistId())
                .orElseThrow(() -> new EntityNotFoundException("Artist", request.getArtistId()));

        Album album = Album.builder()
                .title(request.getTitle())
                .releaseYear(request.getReleaseYear())
                .genre(request.getGenre())
                .artist(artist)
                .build();
        Album saved = albumRepository.save(album);
        return toResponse(saved);
    }

    /** 앨범 수정 */
    @Transactional
    public AlbumDto.Response update(Long id, AlbumDto.Request request) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Album", id));

        if (request.getArtistId() != null && !request.getArtistId().equals(album.getArtist().getId())) {
            Artist newArtist = artistRepository.findById(request.getArtistId())
                    .orElseThrow(() -> new EntityNotFoundException("Artist", request.getArtistId()));
            album.setArtist(newArtist);
        }

        album.setTitle(request.getTitle());
        album.setReleaseYear(request.getReleaseYear());
        album.setGenre(request.getGenre());
        return toResponse(album);
    }

    /** 앨범 삭제 */
    @Transactional
    public void delete(Long id) {
        if (!albumRepository.existsById(id)) {
            throw new EntityNotFoundException("Album", id);
        }
        albumRepository.deleteById(id);
    }

    // ─── 변환 메서드 ──────────────────────────────────────────────

    private AlbumDto.Response toResponse(Album album) {
        return AlbumDto.Response.builder()
                .id(album.getId())
                .title(album.getTitle())
                .releaseYear(album.getReleaseYear())
                .genre(album.getGenre())
                .artist(ArtistDto.Summary.builder()
                        .id(album.getArtist().getId())
                        .name(album.getArtist().getName())
                        .country(album.getArtist().getCountry())
                        .build())
                .songs(album.getSongs().stream()
                        .map(song -> SongDto.Summary.builder()
                                .id(song.getId())
                                .title(song.getTitle())
                                .duration(song.getDuration())
                                .trackNumber(song.getTrackNumber())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    private AlbumDto.Summary toSummary(Album album) {
        return AlbumDto.Summary.builder()
                .id(album.getId())
                .title(album.getTitle())
                .releaseYear(album.getReleaseYear())
                .genre(album.getGenre())
                .build();
    }
}