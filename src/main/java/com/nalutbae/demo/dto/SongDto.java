package com.nalutbae.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * 곡 응답/요청 DTO.
 *
 * <p>Jackson 3 (Boot 4) 호환: @NoArgsConstructor + @AllArgsConstructor 추가.
 */
public final class SongDto {

    private SongDto() {}

    /** 곡 생성/수정 요청 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NonNull
        private String title;

        @Nullable
        private Integer duration;

        @Nullable
        private Integer trackNumber;

        @NonNull
        private Long albumId;
    }

    /** 곡 응답 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String title;
        private Integer duration;
        private Integer trackNumber;
        private AlbumDto.Summary album;
    }

    /** 곡 목록용 요약 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private Long id;
        private String title;
        private Integer duration;
        private Integer trackNumber;
    }
}