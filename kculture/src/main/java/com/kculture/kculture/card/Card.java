package com.kculture.kculture.card;

import com.kculture.kculture.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 카드(PLACE / FOOD / BEAUTY)
 * 사용자들이 직접 올린 관광지, 음식, 화장품 정보
 */
@Entity
@Table(name = "cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {

    public enum CardType {
        PLACE, FOOD, BEAUTY
    }

    public enum SkinType {
        dry, oily, combo, sensitive, unknown
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardType type;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 280)
    private String teaser;

    @Lob
    private String body;

    // ★ Double → BigDecimal, precision/scale 유지
    @Column(precision = 10, scale = 7)
    private BigDecimal lat;

    @Column(precision = 10, scale = 7)
    private BigDecimal lng;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private SkinType skinType;

    @Column(length = 500)
    private String imageUrl;

    /** 작성자 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
