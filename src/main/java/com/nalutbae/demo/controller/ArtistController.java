package com.nalutbae.demo.controller;

import com.nalutbae.demo.dto.ArtistDto;
import com.nalutbae.demo.service.ArtistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 아티스트 REST 컨트롤러.
 *
 * <p>Spring Boot 4 특징 (한글 주석으로 Boot 3과 비교):
 *
 * <h3>1. API 버전관리 (@GetMapping version 속성)</h3>
 * <p>Boot 3에서는 URI 버전관리(/v1/, /v2/)를 수동으로 구현해야 했으나,
 * Boot 4(Spring Framework 7)에서는 @GetMapping의 version 속성과
 * ApiVersionConfigurer로 내장 지원한다.
 * X-API-Version 헤더로 버전을 지정하며, 기본 버전은 1.
 *
 * <h3>2. JSpecify @NonNull</h3>
 * <p>Boot 3에서는 javax.annotation이나 org.springframework.lang을 사용했으나,
 * Boot 4부터는 org.jspecify.annotations 표준을 사용.
 */
@RestController
@RequestMapping("/api/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final ArtistService artistService;

    // ─── V1 API (기본 버전) ───────────────────────────────────────────
    // Boot 3 비교: 버전 구분 없이 /api/artists 하나만 사용.
    // Boot 4: version="1" 속성으로 명시적 버전 지정.

    /**
     * 아티스트 목록 조회 (페이징).
     * V1: 이름, 국가만 반환.
     */
    @GetMapping(version = "1")
    public ResponseEntity<Page<ArtistDto.Summary>> listV1(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(artistService.findAll(pageable));
    }

    /**
     * 아티스트 상세 조회.
     * V1: 소개, 앨범 목록 포함.
     */
    @GetMapping(value = "/{id}", version = "1")
    public ResponseEntity<ArtistDto.Response> getV1(@PathVariable Long id) {
        return ResponseEntity.ok(artistService.findById(id));
    }

    /**
     * 아티스트 이름 검색.
     * V1: 페이징된 요약 목록.
     */
    @GetMapping(value = "/search", version = "1")
    public ResponseEntity<Page<ArtistDto.Summary>> searchV1(
            @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(artistService.searchByName(keyword, pageable));
    }

    // ─── V2 API (확장 버전) ───────────────────────────────────────────
    // Boot 4에서 추가된 버전 라우팅.
    // X-API-Version: 2 헤더로 접근. 기본 버전이 1이므로 V2를 원하면
    // 명시적으로 헤더를 지정해야 함.

    /**
     * 아티스트 상세 조회 (V2).
     * V2: albumCount, recentAlbumTitle 등 확장 필드 포함.
     */
    @GetMapping(value = "/{id}", version = "2")
    public ResponseEntity<ArtistDto.ResponseV2> getV2(@PathVariable Long id) {
        return ResponseEntity.ok(artistService.findByIdV2(id));
    }

    /**
     * 아티스트 목록 조회 (V2).
     * V2: 추가 메타데이터 포함 (향후 확장용).
     */
    @GetMapping(version = "2")
    public ResponseEntity<Page<ArtistDto.Summary>> listV2(
            @PageableDefault(size = 20) Pageable pageable) {
        // V2에서는 향후 추가 필드/포맷 변경 가능
        // 현재는 V1과 동일하나, API 버전관리 데모 목적으로 분리
        return ResponseEntity.ok(artistService.findAll(pageable));
    }

    // ─── CRUD (버전 무관) ──────────────────────────────────────────────

    /** 아티스트 생성 */
    @PostMapping
    public ResponseEntity<ArtistDto.Response> create(
            @Valid @RequestBody ArtistDto.Request request) {
        ArtistDto.Response created = artistService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** 아티스트 수정 */
    @PutMapping("/{id}")
    public ResponseEntity<ArtistDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody ArtistDto.Request request) {
        return ResponseEntity.ok(artistService.update(id, request));
    }

    /** 아티스트 삭제 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        artistService.delete(id);
        return ResponseEntity.noContent().build();
    }
}