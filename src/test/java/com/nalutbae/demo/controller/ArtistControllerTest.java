package com.nalutbae.demo.controller;

import com.nalutbae.demo.domain.entity.Artist;
import com.nalutbae.demo.domain.repository.ArtistRepository;
import com.nalutbae.demo.dto.ArtistDto;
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
 * 아티스트 컨트롤러 테스트.
 *
 * <h2>Spring Boot 4 특징: RestTestClient</h2>
 *
 * <p>Boot 3에서는 MockMvc나 WebTestClient를 사용했으나,
 * Boot 4(Spring Framework 7)에서는 RestTestClient가 새로운 통합 테스트 클라이언트로 도입됨.
 *
 * <p>RestTestClient의 4가지 바인딩 전략:
 * <ol>
 *   <li><b>bindToController()</b> — 컨트롤러 인스턴스에 직접 바인딩 (가장 빠름, Spring 컨텍스트 없음)</li>
 *   <li><b>bindTo(MockMvc)</b> — MockMvc에 바인딩 (Spring MVC 기능 + 시큐리티 테스트)</li>
 *   <li><b>bindToApplicationContext()</b> — 전체 Spring 컨텍스트에 바인딩</li>
 *   <li><b>bindToServer()</b> — 실제 서버에 바인딩 (E2E 테스트)</li>
 * </ol>
 *
 * <p>이 테스트에서는 @AutoConfigureRestTestClient를 사용하여
 * RestTestClient를 자동 주입받아 API 버전관리를 함께 테스트한다.
 *
 * <h3>Boot 3과의 차이점:</h3>
 * <ul>
 *   <li>Boot 3: @AutoConfigureMockMvc — org.springframework.boot.test.autoconfigure.web.servlet</li>
 *   <li>Boot 4: @AutoConfigureMockMvc — org.springframework.boot.webmvc.test.autoconfigure (모듈 분리)</li>
 *   <li>Boot 3: WebTestClient (반응형 의존성 필요) 또는 MockMvc 직접 사용</li>
 *   <li>Boot 4: RestTestClient (반응형 의존성 불필요, fluent API)</li>
 * </ul>
 */
@SpringBootTest
@AutoConfigureRestTestClient
@ActiveProfiles("dev")
@DisplayName("아티스트 API 테스트 (RestTestClient)")
class ArtistControllerTest {

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private RestTestClient restTestClient;

    @BeforeEach
    void setUp() {
        // Boot 4: @AutoConfigureRestTestClient가 RestTestClient를 자동 주입
        // Boot 3에서는 MockMvcRequestBuilder + ResultMatcher를 직접 사용해야 했으나,
        // Boot 4의 RestTestClient는 더 직관적인 fluent API 제공
        // 테스트 데이터 초기화
        artistRepository.deleteAll();
    }

    @Test
    @DisplayName("아티스트 생성 — POST /api/artists")
    void createArtist() {
        // when & then
        // Boot 4: RestTestClient fluent API — Boot 3의 MockMvc.perform()보다 간결
        var response = restTestClient.post()
                .uri("/api/artists")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "name": "BTS",
                            "bio": "K-pop 아이돌 그룹",
                            "country": "KR"
                        }
                        """)
                .exchange();

        response.expectStatus().isCreated()
                .expectBody(ArtistDto.Response.class)
                .value(artist -> {
                    assertThat(artist.getName()).isEqualTo("BTS");
                    assertThat(artist.getCountry()).isEqualTo("KR");
                });
    }

    @Test
    @DisplayName("아티스트 목록 조회 (V1) — GET /api/artists")
    void listArtistsV1() {
        // given
        artistRepository.save(Artist.builder()
                .name("BLACKPINK")
                .country("KR")
                .build());

        // when & then
        // Boot 4: API 버전관리 — X-API-Version 헤더로 버전 지정
        // version=1은 기본값이므로 헤더 없이도 동작
        restTestClient.get()
                .uri("/api/artists")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").isNotEmpty()
                .jsonPath("$.content[0].name").isEqualTo("BLACKPINK");
    }

    @Test
    @DisplayName("아티스트 상세 조회 — GET /api/artists/{id}")
    void getArtistById() {
        // given
        Artist saved = artistRepository.save(Artist.builder()
                .name("아이유")
                .bio("한국의 싱어송라이터")
                .country("KR")
                .build());

        // when & then
        restTestClient.get()
                .uri("/api/artists/{id}", saved.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(ArtistDto.Response.class)
                .value(artist -> {
                    assertThat(artist.getName()).isEqualTo("아이유");
                    assertThat(artist.getBio()).isEqualTo("한국의 싱어송라이터");
                });
    }

    @Test
    @DisplayName("아티스트 검색 — GET /api/artists/search?keyword=BTS")
    void searchArtists() {
        // given
        artistRepository.save(Artist.builder().name("BTS").country("KR").build());
        artistRepository.save(Artist.builder().name("BLACKPINK").country("KR").build());

        // when & then
        restTestClient.get()
                .uri("/api/artists/search?keyword=BTS")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content.length()").isEqualTo(1)
                .jsonPath("$.content[0].name").isEqualTo("BTS");
    }

    @Test
    @DisplayName("API 버전 V2 — X-API-Version: 2")
    void listArtistsV2() {
        // given
        artistRepository.save(Artist.builder()
                .name("NewJeans")
                .country("KR")
                .build());

        // when & then
        // Boot 4: 명시적 버전 2 지정
        // Boot 3에서는 이 기능이 존재하지 않음
        restTestClient.get()
                .uri("/api/artists")
                .header("X-API-Version", "2")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("존재하지 않는 아티스트 — 404")
    void getArtistNotFound() {
        restTestClient.get()
                .uri("/api/artists/999")
                .exchange()
                .expectStatus().isNotFound();
    }
}