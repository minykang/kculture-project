package com.kculture.kculture.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Transactional
    public User register(String email, String rawPassword, String displayName) {
        if (repo.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setDisplayName(displayName);
        u.setRole(User.Role.USER);

        User saved = repo.save(u);
        // DB에서 DEFAULT로 채워진 created_at 등을 반영하려고 재조회
        return repo.findById(saved.getId())
                .orElseThrow(() -> new IllegalStateException("User persisted but not found"));
    }

    @Transactional(readOnly = true)
    public User login(String email, String rawPassword) {
        User u = repo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!encoder.matches(rawPassword, u.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return u;
    }
    @Transactional(readOnly = true)
    public User loadByEmail(String email) {
        return repo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}

