package com.nalutbae.demo.controller;

import com.nalutbae.demo.dto.AlbumDto;
import com.nalutbae.demo.service.AlbumService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 앨범 REST 컨트롤러.
 *
 * <p>Spring Boot 4: API 버전관리(version 속성) 데모 포함.
 */
@RestController
@RequestMapping("/api/albums")
@RequiredArgsConstructor
public class AlbumController {

    private final AlbumService albumService;

    // ─── V1 API ─────────────────────────────────────────────────────────

    /** 앨범 목록 조회 (페이징) */
    @GetMapping(version = "1")
    public ResponseEntity<Page<AlbumDto.Summary>> listV1(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(albumService.findAll(pageable));
    }

    /** 앨범 상세 조회 */
    @GetMapping(value = "/{id}", version = "1")
    public ResponseEntity<AlbumDto.Response> getV1(@PathVariable Long id) {
        return ResponseEntity.ok(albumService.findById(id));
    }

    /** 특정 아티스트의 앨범 목록 */
    @GetMapping(value = "/by-artist/{artistId}", version = "1")
    public ResponseEntity<Page<AlbumDto.Summary>> byArtistV1(
            @PathVariable Long artistId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(albumService.findByArtistId(artistId, pageable));
    }

    /** 앨범 제목 검색 */
    @GetMapping(value = "/search", version = "1")
    public ResponseEntity<Page<AlbumDto.Summary>> searchV1(
            @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(albumService.searchByTitle(keyword, pageable));
    }

    // ─── V2 API ─────────────────────────────────────────────────────────

    /** 앨범 목록 조회 (V2) — 향후 확장 포맷 */
    @GetMapping(version = "2")
    public ResponseEntity<Page<AlbumDto.Summary>> listV2(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(albumService.findAll(pageable));
    }

    // ─── CRUD (버전 무관) ──────────────────────────────────────────────

    /** 앨범 생성 */
    @PostMapping
    public ResponseEntity<AlbumDto.Response> create(
            @Valid @RequestBody AlbumDto.Request request) {
        AlbumDto.Response created = albumService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** 앨범 수정 */
    @PutMapping("/{id}")
    public ResponseEntity<AlbumDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody AlbumDto.Request request) {
        return ResponseEntity.ok(albumService.update(id, request));
    }

    /** 앨범 삭제 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        albumService.delete(id);
        return ResponseEntity.noContent().build();
    }
}