package com.kculture.kculture.file;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class S3Controller {

    private final S3Service s3Service;

    /**
     * 업로드용 presign URL 생성
     * body: { "dir": "images/beauty", "contentType": "image/jpeg" }
     * res : { "key": "...", "url": "https://..." }
     */
    @PostMapping("/api/files/presign/upload")
    public ResponseEntity<UploadRes> presignUpload(@RequestBody UploadReq req) {
        String dir = (req.dir() == null || req.dir().isBlank()) ? "images" : req.dir();

        // 키 생성 규칙(원하는 규칙으로 변경 가능)
        String key = dir + "/" + UUID.randomUUID();

        String url = s3Service.generateUploadUrl(
                key,
                req.contentType(),
                Duration.ofMinutes(10)
        );

        return ResponseEntity.ok(new UploadRes(key, url));
    }

    /**
     * 읽기용 presign URL 생성
     * /api/files/presign/read?key=...
     * res: { "url": "https://..." }
     */
    @GetMapping("/api/files/presign/read")
    public ResponseEntity<ReadRes> presignRead(@RequestParam String key) {
        String url = s3Service.generateReadUrl(key, Duration.ofMinutes(10));
        return ResponseEntity.ok(new ReadRes(url));
    }

    // ---- DTOs (record로 간단히) ----
    public record UploadReq(String dir, String contentType) {}
    public record UploadRes(String key, String url) {}
    public record ReadRes(String url) {}
}
