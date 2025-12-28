package com.kculture.kculture.onboarding.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "user_pref",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id","namespace","pref_key"})
)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class UserPref {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="user_id", nullable=false)
    private Long userId;

    @Column(nullable=false)
    private String namespace;

    @Column(name="pref_key", nullable=false)
    private String key;

    @Column(name="value_float")
    private Double valueFloat;

    @Column(name="value_text")
    private String valueText;
}
