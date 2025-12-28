package com.kculture.kculture.file;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import java.util.Map;

/**
 * 인증 전제: JwtAuthFilter로 userId 추출 가능하다고 가정
 * 로그인 사용자 ID는 예시로 SecurityContext에서 Long 값으로 얻는다고 가정 (getCurrentUserId())
 */
@RestController
@RequiredArgsConstructor
public class UserFileController {

    private final UserFileRepository repo;
    private final S3Service s3Service;

    // ===== 1) 업로드 커밋: PUT 성공 후 DB에 기록 =====
    @PostMapping("/api/files/commit")
    public ResponseEntity<?> commit(@RequestBody CommitReq req) {
        Long userId = getCurrentUserId();

        // S3에 실제로 존재하는지 확인 (실패 시 404/403류 예외)
        s3Service.assertExists(req.key());

        UserFile uf = UserFile.builder()
                .ownerId(userId)
                .s3Key(req.key())
                .fileName(req.fileName())
                .contentType(req.contentType())
                .size(req.size())
                .visibility(UserFile.Visibility.PRIVATE) // 기본 비공개
                .build();

        uf = repo.save(uf);

        String previewUrl = s3Service.generateReadUrl(uf.getS3Key(), Duration.ofMinutes(10));
        return ResponseEntity.ok(Map.of(
                "id", uf.getId(),
                "key", uf.getS3Key(),
                "previewUrl", previewUrl
        ));
    }

    public record CommitReq(String key, String fileName, String contentType, Long size) {}

    // ===== 2) presign-read: 권한 검사 후 읽기 URL 발급 =====
    @GetMapping("/api/files/{id}/url")
    public ResponseEntity<?> getViewUrl(@PathVariable Long id,
                                        @RequestParam(defaultValue = "600") long ttlSec,
                                        @RequestParam(required = false) String token) {
        Long me = tryGetCurrentUserIdOrNull();

        UserFile uf = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("not found"));

        boolean allowed = switch (uf.getVisibility()) {
            case PUBLIC -> true;
            case PRIVATE -> me != null && uf.getOwnerId().equals(me);
            case LINK -> token != null && token.equals(uf.getShareToken());
        };
        if (!allowed) return ResponseEntity.status(403).body(Map.of("error", "forbidden"));

        String url = s3Service.generateReadUrl(uf.getS3Key(), Duration.ofSeconds(ttlSec));
        return ResponseEntity.ok(Map.of("url", url));
    }

    // ===== 3) 공개 설정 변경 (owner만) =====
    @PostMapping("/api/files/{id}/share")
    public ResponseEntity<?> changeVisibility(@PathVariable Long id, @RequestBody ShareReq req) {
        Long me = getCurrentUserId();
        UserFile uf = repo.findByIdAndOwnerId(id, me).orElseThrow();

        uf.setVisibility(UserFile.Visibility.valueOf(req.visibility()));
        if (uf.getVisibility() == UserFile.Visibility.LINK) {
            uf.setShareToken(req.token() != null ? req.token() : TokenUtil.random());
        } else {
            uf.setShareToken(null);
        }
        repo.save(uf);

        return ResponseEntity.ok(Map.of(
                "id", uf.getId(),
                "visibility", uf.getVisibility().name(),
                "shareToken", uf.getShareToken()
        ));
    }
    public record ShareReq(String visibility, String token) {}

    // ======= 유틸: 현재 로그인 사용자 ID 얻기 (프로젝트에 맞게 구현) =======
    private Long getCurrentUserId() {
        Long id = tryGetCurrentUserIdOrNull();
        if (id == null) throw new RuntimeException("unauthorized");
        return id;
    }
    private Long tryGetCurrentUserIdOrNull() {
        // TODO: 너의 프로젝트의 SecurityContext/JWT 사용자 객체에서 userId 꺼내기
        // 예) return ((JwtUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getId();
        return 1L; // 임시 (테스트용). 실제 구현으로 바꿔!
    }
}
