package com.kculture.kculture.file;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserFileRepository extends JpaRepository<UserFile, Long> {
    Optional<UserFile> findByIdAndOwnerId(Long id, Long ownerId);
    List<UserFile> findByOwnerIdAndVisibility(Long ownerId, UserFile.Visibility v);
    Optional<UserFile> findByIdAndVisibilityAndShareToken(Long id, UserFile.Visibility v, String token);
}
