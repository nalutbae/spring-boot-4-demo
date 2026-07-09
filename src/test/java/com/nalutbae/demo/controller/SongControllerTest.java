package com.nalutbae.demo.controller;

import com.nalutbae.demo.domain.entity.Album;
import com.nalutbae.demo.domain.entity.Artist;
import com.nalutbae.demo.domain.repository.AlbumRepository;
import com.nalutbae.demo.domain.repository.ArtistRepository;
import com.nalutbae.demo.domain.repository.SongRepository;
import com.nalutbae.demo.dto.SongDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 곡 컨트롤러 통합 테스트 — Spring Boot 4 RestTestClient 사용.
 *
 * <h3>Boot 4 특징: RestTestClient + 모듈화된 테스트 의존성</h3>
 * <ul>
 *   <li>Boot 3: spring-boot-starter-test에 모든 테스트 의존성이 포함</li>
 *   <li>Boot 4: spring-boot-starter-webmvc-test (MVC 전용), spring-boot-starter-webflux-test (반응형 전용)으로 분리</li>
 * </ul>
 */
@SpringBootTest
@AutoConfigureRestTestClient
@ActiveProfiles("dev")
@DisplayName("곡 API 테스트 (RestTestClient)")
class SongControllerTest {

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private RestTestClient restTestClient;

    private Long artistId;
    private Long albumId;

    @BeforeEach
    void setUp() {
        songRepository.deleteAll();
        albumRepository.deleteAll();
        artistRepository.deleteAll();

        // 테스트용 아티스트 + 앨범을 직접 생성하여 ID 보장
        Artist artist = artistRepository.save(Artist.builder()
                .name("BTS")
                .country("KR")
                .build());
        artistId = artist.getId();

        Album album = albumRepository.save(Album.builder()
                .title("BE")
                .releaseYear(2020)
                .genre("K-Pop")
                .artist(artist)
                .build());
        albumId = album.getId();
    }

    @Test
    @DisplayName("곡 생성 — POST /api/songs")
    void createSong() {
        String songJson = String.format("""
                {
                    "title": "Life Goes On",
                    "duration": 235,
                    "trackNumber": 2,
                    "albumId": %d
                }
                """, albumId);

        var response = restTestClient.post()
                .uri("/api/songs")
                .contentType(MediaType.APPLICATION_JSON)
                .body(songJson)
                .exchange();

        response.expectStatus().isCreated()
                .expectBody(SongDto.Response.class)
                .value(song -> {
                    assertThat(song.getTitle()).isEqualTo("Life Goes On");
                    assertThat(song.getDuration()).isEqualTo(235);
                });
    }

    @Test
    @DisplayName("곡 목록 조회 (V1) — GET /api/songs")
    void listSongsV1() {
        restTestClient.get()
                .uri("/api/songs")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("API 버전 V2 — X-API-Version: 2")
    void listSongsV2() {
        restTestClient.get()
                .uri("/api/songs")
                .header("X-API-Version", "2")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("존재하지 않는 곡 — 404")
    void getSongNotFound() {
        restTestClient.get()
                .uri("/api/songs/999")
                .exchange()
                .expectStatus().isNotFound();
    }
}