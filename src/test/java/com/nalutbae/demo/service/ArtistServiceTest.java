package com.nalutbae.demo.service;

import com.nalutbae.demo.domain.entity.Artist;
import com.nalutbae.demo.domain.repository.ArtistRepository;
import com.nalutbae.demo.dto.ArtistDto;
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
 * 아티스트 서비스 단위 테스트.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>서비스 레이어 단위 테스트 — Spring 컨텍스트 없이 빠른 실행</li>
 *   <li>Mockito 확장으로 의존성 모킹</li>
 *   <li>JSpecify @NonNull 파라미터 검증도 서비스 레이어에서 테스트</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("아티스트 서비스 단위 테스트")
class ArtistServiceTest {

    @Mock
    private ArtistRepository artistRepository;

    @InjectMocks
    private ArtistService artistService;

    private Artist testArtist;

    @BeforeEach
    void setUp() {
        testArtist = Artist.builder()
                .name("BTS")
                .bio("K-pop 아이돌 그룹")
                .country("KR")
                .build();
        // 리플렉션으로 id 설정 (JPA가 관리하는 필드)
        try {
            var idField = Artist.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(testArtist, 1L);
        } catch (Exception e) {
            // 테스트 환경에서만 사용
        }
    }

    @Test
    @DisplayName("아티스트 ID로 조회 성공")
    void findById_Success() {
        when(artistRepository.findById(1L)).thenReturn(Optional.of(testArtist));

        ArtistDto.Response found = artistService.findById(1L);

        assertThat(found.getName()).isEqualTo("BTS");
        assertThat(found.getCountry()).isEqualTo("KR");
        verify(artistRepository).findById(1L);
    }

    @Test
    @DisplayName("아티스트 ID로 조회 실패 — 존재하지 않는 ID")
    void findById_NotFound() {
        when(artistRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> artistService.findById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Artist")
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("아티스트 생성 성공")
    void create_Success() {
        ArtistDto.Request request = ArtistDto.Request.builder()
                .name("BTS")
                .bio("K-pop 아이돌 그룹")
                .country("KR")
                .build();

        when(artistRepository.save(any(Artist.class))).thenReturn(testArtist);

        ArtistDto.Response created = artistService.create(request);

        assertThat(created.getName()).isEqualTo("BTS");
        assertThat(created.getCountry()).isEqualTo("KR");
        verify(artistRepository).save(any(Artist.class));
    }

    @Test
    @DisplayName("아티스트 수정 성공")
    void update_Success() {
        ArtistDto.Request request = ArtistDto.Request.builder()
                .name("BTS Updated")
                .bio("Updated bio")
                .country("US")
                .build();

        when(artistRepository.findById(1L)).thenReturn(Optional.of(testArtist));

        ArtistDto.Response updated = artistService.update(1L, request);

        assertThat(updated).isNotNull();
        verify(artistRepository).findById(1L);
    }

    @Test
    @DisplayName("아티스트 삭제 성공")
    void delete_Success() {
        when(artistRepository.existsById(1L)).thenReturn(true);
        doNothing().when(artistRepository).deleteById(1L);

        artistService.delete(1L);

        verify(artistRepository).deleteById(1L);
    }

    @Test
    @DisplayName("아티스트 삭제 실패 — 존재하지 않는 ID")
    void delete_NotFound() {
        when(artistRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> artistService.delete(999L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("아티스트 목록 조회 (페이징)")
    void findAll_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Artist> page = new PageImpl<>(List.of(testArtist), pageable, 1);
        when(artistRepository.findAll(pageable)).thenReturn(page);

        Page<ArtistDto.Summary> result = artistService.findAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("BTS");
    }

    @Test
    @DisplayName("아티스트 이름 검색 — QueryDSL 사용")
    void searchByName_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Artist> page = new PageImpl<>(List.of(testArtist), pageable, 1);
        when(artistRepository.searchByName("BTS", pageable)).thenReturn(page);

        Page<ArtistDto.Summary> result = artistService.searchByName("BTS", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("BTS");
        verify(artistRepository).searchByName("BTS", pageable);
    }
}