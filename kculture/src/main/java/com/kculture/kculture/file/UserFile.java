package com.kculture.kculture.file;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "user_files")
public class UserFile {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private Long ownerId;        // 업로더(소유자)
    @Column(nullable = false, length = 512) private String s3Key;
    @Column(nullable = false, length = 200) private String fileName;
    @Column(nullable = false, length = 100) private String contentType;
    @Column(nullable = false) private Long size;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Visibility visibility; // PRIVATE, PUBLIC, LINK

    @Column(length = 64) private String shareToken;        // LINK 공유시
    @Column(nullable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;

    public enum Visibility { PRIVATE, PUBLIC, LINK }

    @PrePersist void prePersist() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
        if (visibility == null) visibility = Visibility.PRIVATE;
    }

    @PreUpdate void preUpdate() {
        updatedAt = Instant.now();
    }
}
