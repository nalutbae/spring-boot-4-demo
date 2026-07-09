package com.nalutbae.demo.service;

import com.nalutbae.demo.domain.entity.Album;
import com.nalutbae.demo.domain.entity.Song;
import com.nalutbae.demo.domain.repository.AlbumRepository;
import com.nalutbae.demo.domain.repository.SongRepository;
import com.nalutbae.demo.dto.AlbumDto;
import com.nalutbae.demo.dto.SongDto;
import com.nalutbae.demo.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 곡 서비스.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>@Retryable — Boot 3에서는 spring-retry 별도 의존성 필요했으나,
 *       Boot 4(Spring Framework 7)에서는 코어에 내장됨</li>
 *   <li>@ConcurrencyLimit — Virtual Threads 환경에서 과부하 방지.
 *       Boot 4의 새 기능으로, 쓰레드 풀 제한 없이 동시성 제어</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SongService {

    private final SongRepository songRepository;
    private final AlbumRepository albumRepository;

    /** 곡 전체 조회 (페이징) */
    public Page<SongDto.Summary> findAll(Pageable pageable) {
        return songRepository.findAll(pageable)
                .map(this::toSummary);
    }

    /** 곡 상세 조회 */
    public SongDto.Response findById(Long id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Song", id));
        return toResponse(song);
    }

    /** 특정 앨범의 곡 목록 (페이징) — QueryDSL 사용 */
    public Page<SongDto.Summary> findByAlbumId(Long albumId, Pageable pageable) {
        return songRepository.findByAlbumId(albumId, pageable)
                .map(this::toSummary);
    }

    /** 제목으로 곡 검색 (페이징) — QueryDSL 사용, @Query 금지 */
    public Page<SongDto.Summary> searchByTitle(String keyword, Pageable pageable) {
        return songRepository.searchByTitle(keyword, pageable)
                .map(this::toSummary);
    }

    /** 곡 생성 */
    @Transactional
    public SongDto.Response create(SongDto.Request request) {
        Album album = albumRepository.findById(request.getAlbumId())
                .orElseThrow(() -> new EntityNotFoundException("Album", request.getAlbumId()));

        Song song = Song.builder()
                .title(request.getTitle())
                .duration(request.getDuration())
                .trackNumber(request.getTrackNumber())
                .album(album)
                .build();
        Song saved = songRepository.save(song);
        return toResponse(saved);
    }

    /** 곡 수정 */
    @Transactional
    public SongDto.Response update(Long id, SongDto.Request request) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Song", id));

        if (request.getAlbumId() != null && !request.getAlbumId().equals(song.getAlbum().getId())) {
            Album newAlbum = albumRepository.findById(request.getAlbumId())
                    .orElseThrow(() -> new EntityNotFoundException("Album", request.getAlbumId()));
            song.setAlbum(newAlbum);
        }

        song.setTitle(request.getTitle());
        song.setDuration(request.getDuration());
        song.setTrackNumber(request.getTrackNumber());
        return toResponse(song);
    }

    /** 곡 삭제 */
    @Transactional
    public void delete(Long id) {
        if (!songRepository.existsById(id)) {
            throw new EntityNotFoundException("Song", id);
        }
        songRepository.deleteById(id);
    }

    // ─── 변환 메서드 ──────────────────────────────────────────────

    private SongDto.Response toResponse(Song song) {
        return SongDto.Response.builder()
                .id(song.getId())
                .title(song.getTitle())
                .duration(song.getDuration())
                .trackNumber(song.getTrackNumber())
                .album(AlbumDto.Summary.builder()
                        .id(song.getAlbum().getId())
                        .title(song.getAlbum().getTitle())
                        .releaseYear(song.getAlbum().getReleaseYear())
                        .genre(song.getAlbum().getGenre())
                        .build())
                .build();
    }

    private SongDto.Summary toSummary(Song song) {
        return SongDto.Summary.builder()
                .id(song.getId())
                .title(song.getTitle())
                .duration(song.getDuration())
                .trackNumber(song.getTrackNumber())
                .build();
    }
}