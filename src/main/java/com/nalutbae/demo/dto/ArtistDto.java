package com.nalutbae.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * 아티스트 응답/요청 DTO.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>JSpecify @NonNull/@Nullable 사용 (Boot 3에서는 javax.annotation 사용)</li>
 *   <li>Jackson 3 (tools.jackson) 호환 — @NoArgsConstructor + @AllArgsConstructor 필요</li>
 * </ul>
 *
 * <p>Jackson 3은 Record를 완벽히 지원하나, Lombok @Data + @Builder 조합에서는
 * 기본 생성자가 필요하므로 @NoArgsConstructor + @AllArgsConstructor를 추가.
 * Boot 3(Jackson 2.x)에서는 @Data만으로도 deserialization이 가능했으나,
 * Boot 4(Jackson 3)에서는 생성자 탐색 로직이 변경됨.
 */
public final class ArtistDto {

    private ArtistDto() {}  // 유틸리티 클래스 인스턴스화 방지

    /** 아티스트 생성/수정 요청 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NonNull
        private String name;

        @Nullable
        private String bio;

        @Nullable
        private String country;
    }

    /** 아티스트 응답 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String name;
        private String bio;
        private String country;
        private List<AlbumDto.Summary> albums;
    }

    /** 아티스트 목록용 요약 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private Long id;
        private String name;
        private String country;
    }

    /**
     * 아티스트 V2 응답 — API 버전관리 데모용 확장 DTO.
     *
     * <p>Spring Boot 4 특징: @GetMapping(version="2")로 V2 엔드포인트에서만 반환.
     * Boot 3에서는 URI 수동 분리(/v2/artists)가 필요했으나,
     * Boot 4에서는 ApiVersionConfigurer + version 속성로 내장 지원.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResponseV2 {
        private Long id;
        private String name;
        private String bio;
        private String country;
        private int albumCount;          // V2 전용: 앨범 수
        private String recentAlbumTitle;  // V2 전용: 최근 앨범 제목
        private List<AlbumDto.Summary> albums;
    }
}