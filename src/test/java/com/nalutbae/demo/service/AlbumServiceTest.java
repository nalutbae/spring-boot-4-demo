package com.nalutbae.demo.service;

import com.nalutbae.demo.domain.entity.Album;
import com.nalutbae.demo.domain.entity.Artist;
import com.nalutbae.demo.domain.repository.AlbumRepository;
import com.nalutbae.demo.domain.repository.ArtistRepository;
import com.nalutbae.demo.dto.AlbumDto;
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
 * 앨범 서비스 단위 테스트.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("앨범 서비스 단위 테스트")
class AlbumServiceTest {

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private ArtistRepository artistRepository;

    @InjectMocks
    private AlbumService albumService;

    private Artist testArtist;
    private Album testAlbum;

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
    }

    private void setId(Object entity, Long id) {
        try {
            var field = entity.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (Exception e) { /* 테스트용 */ }
    }

    @Test
    @DisplayName("앨범 ID로 조회 성공")
    void findById_Success() {
        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));

        AlbumDto.Response found = albumService.findById(1L);

        assertThat(found.getTitle()).isEqualTo("BE");
        assertThat(found.getGenre()).isEqualTo("K-Pop");
        verify(albumRepository).findById(1L);
    }

    @Test
    @DisplayName("앨범 ID로 조회 실패 — 존재하지 않는 ID")
    void findById_NotFound() {
        when(albumRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> albumService.findById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Album");
    }

    @Test
    @DisplayName("앨범 생성 성공")
    void create_Success() {
        AlbumDto.Request request = AlbumDto.Request.builder()
                .title("BE")
                .releaseYear(2020)
                .genre("K-Pop")
                .artistId(1L)
                .build();

        when(artistRepository.findById(1L)).thenReturn(Optional.of(testArtist));
        when(albumRepository.save(any(Album.class))).thenReturn(testAlbum);

        AlbumDto.Response created = albumService.create(request);

        assertThat(created).isNotNull();
        verify(albumRepository).save(any(Album.class));
    }

    @Test
    @DisplayName("앨범 생성 실패 — 존재하지 않는 아티스트 ID")
    void create_ArtistNotFound() {
        AlbumDto.Request request = AlbumDto.Request.builder()
                .title("BE")
                .artistId(999L)
                .build();

        when(artistRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> albumService.create(request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Artist");
    }

    @Test
    @DisplayName("앨범 수정 성공")
    void update_Success() {
        AlbumDto.Request request = AlbumDto.Request.builder()
                .title("BE Deluxe")
                .releaseYear(2021)
                .genre("K-Pop")
                .artistId(1L)
                .build();

        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));

        AlbumDto.Response updated = albumService.update(1L, request);

        assertThat(updated).isNotNull();
        verify(albumRepository).findById(1L);
    }

    @Test
    @DisplayName("앨범 삭제 성공")
    void delete_Success() {
        when(albumRepository.existsById(1L)).thenReturn(true);
        doNothing().when(albumRepository).deleteById(1L);

        albumService.delete(1L);

        verify(albumRepository).deleteById(1L);
    }

    @Test
    @DisplayName("앨범 삭제 실패 — 존재하지 않는 ID")
    void delete_NotFound() {
        when(albumRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> albumService.delete(999L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("아티스트 ID로 앨범 목록 조회 — QueryDSL")
    void findByArtistId_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Album> page = new PageImpl<>(List.of(testAlbum), pageable, 1);
        when(albumRepository.findByArtistId(1L, pageable)).thenReturn(page);

        Page<AlbumDto.Summary> result = albumService.findByArtistId(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(albumRepository).findByArtistId(1L, pageable);
    }

    @Test
    @DisplayName("앨범 제목 검색 — QueryDSL")
    void searchByTitle_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Album> page = new PageImpl<>(List.of(testAlbum), pageable, 1);
        when(albumRepository.searchByTitle("BE", pageable)).thenReturn(page);

        Page<AlbumDto.Summary> result = albumService.searchByTitle("BE", pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(albumRepository).searchByTitle("BE", pageable);
    }
}