package com.nalutbae.demo.controller;

import com.nalutbae.demo.domain.entity.Artist;
import com.nalutbae.demo.domain.repository.AlbumRepository;
import com.nalutbae.demo.domain.repository.ArtistRepository;
import com.nalutbae.demo.dto.AlbumDto;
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
 * 앨범 컨트롤러 통합 테스트 — Spring Boot 4 RestTestClient 사용.
 *
 * <p>Boot 3에서는 MockMvc.perform() + ResultMatcher를 직접 사용해야 했으나,
 * Boot 4의 RestTestClient는 더 직관적인 fluent API를 제공한다.
 *
 * <h3>Boot 3과의 차이점:</h3>
 * <ul>
 *   <li>Boot 3: @AutoConfigureMockMvc — org.springframework.boot.test.autoconfigure.web.servlet</li>
 *   <li>Boot 4: @AutoConfigureRestTestClient — org.springframework.boot.resttestclient.autoconfigure</li>
 *   <li>Boot 3: WebTestClient (반응형 의존성 필요) 또는 MockMvc 직접 사용</li>
 *   <li>Boot 4: RestTestClient (반응형 의존성 불필요, fluent API)</li>
 * </ul>
 */
@SpringBootTest
@AutoConfigureRestTestClient
@ActiveProfiles("dev")
@DisplayName("앨범 API 테스트 (RestTestClient)")
class AlbumControllerTest {

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private RestTestClient restTestClient;

    private Long artistId;

    @BeforeEach
    void setUp() {
        albumRepository.deleteAll();
        artistRepository.deleteAll();

        // 테스트용 아티스트를 직접 생성하여 ID 보장
        Artist artist = artistRepository.save(Artist.builder()
                .name("BTS")
                .country("KR")
                .build());
        artistId = artist.getId();
    }

    @Test
    @DisplayName("앨범 생성 — POST /api/albums")
    void createAlbum() {
        String albumJson = String.format("""
                {
                    "title": "BE",
                    "releaseYear": 2020,
                    "genre": "K-Pop",
                    "artistId": %d
                }
                """, artistId);

        var response = restTestClient.post()
                .uri("/api/albums")
                .contentType(MediaType.APPLICATION_JSON)
                .body(albumJson)
                .exchange();

        response.expectStatus().isCreated()
                .expectBody(AlbumDto.Response.class)
                .value(album -> {
                    assertThat(album.getTitle()).isEqualTo("BE");
                    assertThat(album.getGenre()).isEqualTo("K-Pop");
                });
    }

    @Test
    @DisplayName("앨범 목록 조회 (V1) — GET /api/albums")
    void listAlbumsV1() {
        restTestClient.get()
                .uri("/api/albums")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("API 버전 V2 — X-API-Version: 2")
    void listAlbumsV2() {
        restTestClient.get()
                .uri("/api/albums")
                .header("X-API-Version", "2")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("존재하지 않는 앨범 — 404")
    void getAlbumNotFound() {
        restTestClient.get()
                .uri("/api/albums/999")
                .exchange()
                .expectStatus().isNotFound();
    }
}