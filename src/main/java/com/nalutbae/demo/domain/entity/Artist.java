package com.nalutbae.demo.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * 아티스트 엔티티.
 *
 * <p>Spring Boot 4 특징:
 * <ul>
 *   <li>JSpecify @NonNull 사용 (Boot 3에서는 javax.annotation/@Nullable 혼용)</li>
 *   <li>Jakarta EE 11 jakarta.persistence 사용 (Boot 3도 jakarta이나 EE 11은 Boot 4부터)</li>
 *   <li>Lazy Loading + OSIV 비활성화 조합으로 N+1 문제 방지</li>
 * </ul>
 */
@Entity
@Table(name = "artists")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Artist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 아티스트 이름 (필수).
     * Boot 4: JSpecify @NonNull — 컴파일 타임 널 안전성 보장.
     * Boot 3에서는 @javax.validation.constraints.NotBlank 또는
     * @org.springframework.lang.NonNull 사용.
     */
    @NonNull
    @Column(nullable = false)
    private String name;

    /** 아티스트 소개 */
    private String bio;

    /** 국가 (ISO 3166-1 alpha-2) */
    private String country;

    /**
     * 아티스트 → 앨범 (1:N).
     * cascade=ALL, orphanRemoval=true로 아티스트 삭제 시 앨범도 함께 삭제.
     */
    @OneToMany(mappedBy = "artist", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Album> albums = new ArrayList<>();
}