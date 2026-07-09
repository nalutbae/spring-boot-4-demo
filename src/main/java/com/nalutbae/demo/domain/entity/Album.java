package com.nalutbae.demo.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * 앨범 엔티티.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>JSpecify @NonNull으로 연관관계 필드의 널 안전성 보장</li>
 *   <li>FetchType.LAZY 기본 사용 — Boot 4의 Virtual Threads와 함께
 *       지연로딩 성능 이슈 최소화</li>
 * </ul>
 */
@Entity
@Table(name = "albums")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Album {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 앨범 제목 (필수).
     * Boot 4: JSpecify @NonNull 적용.
     */
    @NonNull
    @Column(nullable = false)
    private String title;

    /** 발매 연도 */
    private Integer releaseYear;

    /** 장르 */
    private String genre;

    /**
     * 앨범 → 아티스트 (N:1).
     * Boot 4: FetchType.LAZY — Virtual Threads 환경에서 지연로딩 안전.
     * Boot 3에서도 LAZY 권장이나, OSIV=true 설정이 많아 실제로는 EAGER처럼 동작하는 경우가 많았음.
     */
    @NonNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    /**
     * 앨범 → 곡 (1:N).
     * cascade=ALL, orphanRemoval=true로 앨범 삭제 시 곡도 함께 삭제.
     */
    @OneToMany(mappedBy = "album", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Song> songs = new ArrayList<>();
}