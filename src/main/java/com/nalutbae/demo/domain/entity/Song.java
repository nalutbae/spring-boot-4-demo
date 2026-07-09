package com.nalutbae.demo.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.jspecify.annotations.NonNull;

/**
 * 곡 엔티티.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>JSpecify @NonNull으로 필수 필드 표시</li>
 *   <li>Jakarta EE 11 @Entity 사용</li>
 * </ul>
 */
@Entity
@Table(name = "songs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 곡 제목 (필수).
     * Boot 4: JSpecify @NonNull 적용.
     */
    @NonNull
    @Column(nullable = false)
    private String title;

    /** 곡 길이 (초 단위) */
    private Integer duration;

    /** 트랙 번호 */
    private Integer trackNumber;

    /**
     * 곡 → 앨범 (N:1).
     * Boot 4: FetchType.LAZY — Virtual Threads 환경에서 안전한 지연로딩.
     */
    @NonNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;
}