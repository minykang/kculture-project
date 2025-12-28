package com.kculture.kculture.user;

import java.time.LocalDateTime;

public record UserDto(
        Long id,
        String email,
        String displayName,
        String role,
        LocalDateTime createdAt
) {
    public static UserDto from(User u) {
        return new UserDto(
                u.getId(),
                u.getEmail(),
                u.getDisplayName(),
                u.getRole().name(),
                u.getCreatedAt()
        );
    }
}
