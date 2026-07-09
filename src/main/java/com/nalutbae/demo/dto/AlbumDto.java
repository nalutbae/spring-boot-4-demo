package com.nalutbae.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * 앨범 응답/요청 DTO.
 *
 * <p>Jackson 3 (Boot 4) 호환: @NoArgsConstructor + @AllArgsConstructor 추가.
 */
public final class AlbumDto {

    private AlbumDto() {}

    /** 앨범 생성/수정 요청 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NonNull
        private String title;

        @Nullable
        private Integer releaseYear;

        @Nullable
        private String genre;

        @NonNull
        private Long artistId;
    }

    /** 앨범 응답 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String title;
        private Integer releaseYear;
        private String genre;
        private ArtistDto.Summary artist;
        private List<SongDto.Summary> songs;
    }

    /** 앨범 목록용 요약 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private Long id;
        private String title;
        private Integer releaseYear;
        private String genre;
    }
}