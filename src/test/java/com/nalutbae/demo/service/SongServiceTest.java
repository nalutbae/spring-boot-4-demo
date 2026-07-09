package com.nalutbae.demo.service;

import com.nalutbae.demo.domain.entity.Album;
import com.nalutbae.demo.domain.entity.Song;
import com.nalutbae.demo.domain.entity.Artist;
import com.nalutbae.demo.domain.repository.SongRepository;
import com.nalutbae.demo.domain.repository.AlbumRepository;
import com.nalutbae.demo.dto.SongDto;
import com.nalutbae.demo.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 곡 서비스 단위 테스트.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>@Retryable이 코어에 내장 — 서비스 메서드에 재시도 로직 적용 가능</li>
 *   <li>@ConcurrencyLimit — Virtual Threads 환경에서 동시성 제한</li>
 *   <li>단위 테스트에서는 Spring 컨텍스트 없이 Mockito로 모킹</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("곡 서비스 단위 테스트")
class SongServiceTest {

    @Mock
    private SongRepository songRepository;

    @Mock
    private AlbumRepository albumRepository;

    @InjectMocks
    private SongService songService;

    private Artist testArtist;
    private Album testAlbum;
    private Song testSong;

    @BeforeEach
    void setUp() {
        testArtist = Artist.builder()
                .name("BTS")
                .country("KR")
                .build();
        setId(testArtist, 1L);

        testAlbum = Album.builder()
                .title("BE")
                .releaseYear(2020)
                .genre("K-Pop")
                .artist(testArtist)
                .build();
        setId(testAlbum, 1L);

        testSong = Song.builder()
                .title("Life Goes On")
                .duration(235)
                .trackNumber(2)
                .album(testAlbum)
                .build();
        setId(testSong, 1L);
    }

    private void setId(Object entity, Long id) {
        try {
            var field = entity.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (Exception e) { /* 테스트용 */ }
    }

    @Test
    @DisplayName("곡 ID로 조회 성공")
    void findById_Success() {
        when(songRepository.findById(1L)).thenReturn(Optional.of(testSong));

        SongDto.Response found = songService.findById(1L);

        assertThat(found.getTitle()).isEqualTo("Life Goes On");
        assertThat(found.getDuration()).isEqualTo(235);
        verify(songRepository).findById(1L);
    }

    @Test
    @DisplayName("곡 ID로 조회 실패 — 존재하지 않는 ID")
    void findById_NotFound() {
        when(songRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> songService.findById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Song");
    }

    @Test
    @DisplayName("곡 생성 성공")
    void create_Success() {
        SongDto.Request request = SongDto.Request.builder()
                .title("Life Goes On")
                .duration(235)
                .trackNumber(2)
                .albumId(1L)
                .build();

        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));
        when(songRepository.save(any(Song.class))).thenReturn(testSong);

        SongDto.Response created = songService.create(request);

        assertThat(created).isNotNull();
        verify(songRepository).save(any(Song.class));
    }

    @Test
    @DisplayName("곡 생성 실패 — 존재하지 않는 앨범 ID")
    void create_AlbumNotFound() {
        SongDto.Request request = SongDto.Request.builder()
                .title("Test Song")
                .albumId(999L)
                .build();

        when(albumRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> songService.create(request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Album");
    }

    @Test
    @DisplayName("곡 수정 성공")
    void update_Success() {
        SongDto.Request request = SongDto.Request.builder()
                .title("Life Goes On (Remix)")
                .duration(240)
                .trackNumber(2)
                .albumId(1L)
                .build();

        when(songRepository.findById(1L)).thenReturn(Optional.of(testSong));

        SongDto.Response updated = songService.update(1L, request);

        assertThat(updated).isNotNull();
        verify(songRepository).findById(1L);
    }

    @Test
    @DisplayName("곡 삭제 성공")
    void delete_Success() {
        when(songRepository.existsById(1L)).thenReturn(true);
        doNothing().when(songRepository).deleteById(1L);

        songService.delete(1L);

        verify(songRepository).deleteById(1L);
    }

    @Test
    @DisplayName("곡 삭제 실패 — 존재하지 않는 ID")
    void delete_NotFound() {
        when(songRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> songService.delete(999L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("앨범 ID로 곡 목록 조회 — QueryDSL")
    void findByAlbumId_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Song> page = new PageImpl<>(List.of(testSong), pageable, 1);
        when(songRepository.findByAlbumId(1L, pageable)).thenReturn(page);

        Page<SongDto.Summary> result = songService.findByAlbumId(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(songRepository).findByAlbumId(1L, pageable);
    }

    @Test
    @DisplayName("곡 제목 검색 — QueryDSL")
    void searchByTitle_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Song> page = new PageImpl<>(List.of(testSong), pageable, 1);
        when(songRepository.searchByTitle("Life", pageable)).thenReturn(page);

        Page<SongDto.Summary> result = songService.searchByTitle("Life", pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(songRepository).searchByTitle("Life", pageable);
    }
}