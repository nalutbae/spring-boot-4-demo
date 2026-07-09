package com.nalutbae.demo.config;

import com.nalutbae.demo.domain.entity.Album;
import com.nalutbae.demo.domain.entity.Artist;
import com.nalutbae.demo.domain.entity.Song;
import com.nalutbae.demo.domain.repository.AlbumRepository;
import com.nalutbae.demo.domain.repository.ArtistRepository;
import com.nalutbae.demo.domain.repository.SongRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 개발 환경 시드 데이터 초기화.
 *
 * <p>seed-data.json 파일에서 아티스트/앨범/곡 데이터를 읽어
 * H2 인메모리 데이터베이스에 주입한다.
 * dev 프로파일에서만 실행되며, 이미 데이터가 있으면 건너뛴다.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>Jackson 3 (tools.jackson) 환경에서도 ObjectMapper는 여전히
 *       com.fasterxml.jackson.databind 패키지로 제공됨</li>
 *   <li>Virtual Threads 환경에서 ApplicationRunner가 가상 스레드로 실행</li>
 * </ul>
 *
 * <p>주의: Boot 4의 자동설정이 ObjectMapper 빈을 항상 노출하지 않을 수 있으므로,
 * 메서드 파라미터 대신 직접 new ObjectMapper()로 생성하여 사용한다.
 */
@Configuration
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final SongRepository songRepository;

    @Bean
    public ApplicationRunner seedDataRunner() {
        return args -> {
            // 이미 데이터가 있으면 건너뛰기
            if (artistRepository.count() > 0) {
                log.info("[SeedData] 아티스트 데이터가 이미 존재합니다 (count={}). 시드 데이터를 건너뜁니다.",
                        artistRepository.count());
                return;
            }

            log.info("[SeedData] seed-data.json에서 시드 데이터를 로드합니다...");
            ObjectMapper mapper = new ObjectMapper();
            try (InputStream is = new ClassPathResource("seed-data.json").getInputStream()) {
                JsonNode root = mapper.readTree(is);

                List<Artist> savedArtists = new ArrayList<>();
                int albumCount = 0;
                int songCount = 0;

                for (JsonNode artistNode : root.get("artists")) {
                    // 아티스트 생성
                    Artist artist = Artist.builder()
                            .name(artistNode.get("name").asText())
                            .bio(artistNode.get("bio").asText())
                            .country(artistNode.get("country").asText())
                            .build();
                    artist = artistRepository.save(artist);

                    // 앨범 및 곡 생성
                    for (JsonNode albumNode : artistNode.get("albums")) {
                        Album album = Album.builder()
                                .title(albumNode.get("title").asText())
                                .releaseYear(albumNode.has("releaseYear") && !albumNode.get("releaseYear").isNull()
                                        ? albumNode.get("releaseYear").asInt() : null)
                                .genre(albumNode.has("genre") && !albumNode.get("genre").isNull()
                                        ? albumNode.get("genre").asText() : null)
                                .artist(artist)
                                .build();
                        album = albumRepository.save(album);
                        albumCount++;

                        // 곡 생성
                        List<Song> songs = new ArrayList<>();
                        for (JsonNode songNode : albumNode.get("songs")) {
                            Song song = Song.builder()
                                    .title(songNode.get("title").asText())
                                    .duration(songNode.has("duration") && !songNode.get("duration").isNull()
                                            ? songNode.get("duration").asInt() : null)
                                    .trackNumber(songNode.has("trackNumber") && !songNode.get("trackNumber").isNull()
                                            ? songNode.get("trackNumber").asInt() : null)
                                    .album(album)
                                    .build();
                            songs.add(song);
                        }
                        songRepository.saveAll(songs);
                        songCount += songs.size();
                    }

                    savedArtists.add(artist);
                }

                log.info("[SeedData] 시드 데이터 로드 완료: {}명 아티스트, {}개 앨범, {}개 곡",
                        savedArtists.size(), albumCount, songCount);
            }
        };
    }
}