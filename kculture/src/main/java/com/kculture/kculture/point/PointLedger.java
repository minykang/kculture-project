package com.kculture.kculture.point;

import com.kculture.kculture.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "point_ledger")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** FK → users.id */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** 적립(+)/차감(-) */
    @Column(nullable = false)
    private Integer delta;

    /** 적립 이유 (CARD_CREATE, UNLOCK_SPEND 등) */
    @Column(length = 50)
    private String reason;

    /** 참조 타입 (CARD, UNLOCK 등) */
    @Column(length = 30)
    private String refType;

    /** 참조 ID */
    private Long refId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
