package com.kculture.kculture.file;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class S3Service {

    private final S3Client s3Client;
    private final S3Presigner presigner;

    @Value("${cloud.aws.s3.bucket}")
    private String bucket;

    /** 업로드 presign URL 생성 */
    public String generateUploadUrl(String key, String contentType, Duration ttl) {
        String ct = (contentType == null || contentType.isBlank())
                ? "application/octet-stream" : contentType;

        PutObjectRequest put = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(ct)
                .build();

        PutObjectPresignRequest presign = PutObjectPresignRequest.builder()
                .signatureDuration(ttl == null ? Duration.ofMinutes(10) : ttl)
                .putObjectRequest(put)
                .build();

        return presigner.presignPutObject(presign).url().toString();
    }

    /** 읽기 presign URL 생성 */
    public String generateReadUrl(String key, Duration ttl) {
        GetObjectRequest get = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        GetObjectPresignRequest presign = GetObjectPresignRequest.builder()
                .signatureDuration(ttl == null ? Duration.ofMinutes(5) : ttl)
                .getObjectRequest(get)
                .build();

        return presigner.presignGetObject(presign).url().toString();
    }

    /** 객체 존재 확인 (없으면 예외) */
    public void assertExists(String key) {
        s3Client.headObject(HeadObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build());
    }
}
