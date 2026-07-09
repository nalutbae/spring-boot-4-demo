package com.nalutbae.demo.controller;

import com.nalutbae.demo.dto.SongDto;
import com.nalutbae.demo.service.SongService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 곡 REST 컨트롤러.
 *
 * <p>Spring Boot 4: API 버전관리(version 속성) 데모 포함.
 */
@RestController
@RequestMapping("/api/songs")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    // ─── V1 API ─────────────────────────────────────────────────────────

    /** 곡 목록 조회 (페이징) */
    @GetMapping(version = "1")
    public ResponseEntity<Page<SongDto.Summary>> listV1(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(songService.findAll(pageable));
    }

    /** 곡 상세 조회 */
    @GetMapping(value = "/{id}", version = "1")
    public ResponseEntity<SongDto.Response> getV1(@PathVariable Long id) {
        return ResponseEntity.ok(songService.findById(id));
    }

    /** 특정 앨범의 곡 목록 */
    @GetMapping(value = "/by-album/{albumId}", version = "1")
    public ResponseEntity<Page<SongDto.Summary>> byAlbumV1(
            @PathVariable Long albumId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(songService.findByAlbumId(albumId, pageable));
    }

    /** 곡 제목 검색 */
    @GetMapping(value = "/search", version = "1")
    public ResponseEntity<Page<SongDto.Summary>> searchV1(
            @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(songService.searchByTitle(keyword, pageable));
    }

    // ─── V2 API ─────────────────────────────────────────────────────────

    /** 곡 목록 조회 (V2) — 향후 확장 포맷 */
    @GetMapping(version = "2")
    public ResponseEntity<Page<SongDto.Summary>> listV2(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(songService.findAll(pageable));
    }

    // ─── CRUD (버전 무관) ──────────────────────────────────────────────

    /** 곡 생성 */
    @PostMapping
    public ResponseEntity<SongDto.Response> create(
            @Valid @RequestBody SongDto.Request request) {
        SongDto.Response created = songService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** 곡 수정 */
    @PutMapping("/{id}")
    public ResponseEntity<SongDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody SongDto.Request request) {
        return ResponseEntity.ok(songService.update(id, request));
    }

    /** 곡 삭제 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        songService.delete(id);
        return ResponseEntity.noContent().build();
    }
}