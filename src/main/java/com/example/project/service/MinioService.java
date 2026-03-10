package com.example.project.service;

import io.minio.*;
import io.minio.SetBucketPolicyArgs;  // ← добавить импорт
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.bucket}")
    String bucket;

    @PostConstruct
    public void init() throws Exception {
        boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucket).build()
        );
        if (!exists) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(bucket).build()
            );
        }
        setBucketPublicPolicy(bucket);  // ← добавить
    }

    // ← добавить этот метод
    private void setBucketPublicPolicy(String bucket) {
        try {
            String policy = """
                    {
                        "Version": "2012-10-17",
                        "Statement": [
                            {
                                "Effect": "Allow",
                                "Principal": {"AWS": ["*"]},
                                "Action": ["s3:GetObject"],
                                "Resource": ["arn:aws:s3:::%s/*"]
                            }
                        ]
                    }
                    """.formatted(bucket);

            minioClient.setBucketPolicy(
                    SetBucketPolicyArgs.builder()
                            .bucket(bucket)
                            .config(policy)
                            .build()
            );
        } catch (Exception e) {
            log.error("Error setting bucket policy: {}", e.getMessage());
        }
    }

    public String uploadAvatar(MultipartFile file, UUID userId) throws Exception {
        if (!file.getContentType().equals("image/png")
                && !file.getContentType().equals("image/jpeg")) {
            throw new IllegalArgumentException("Only PNG/JPG allowed");
        }

        String filename = "avatars/" + userId + "_" + file.getOriginalFilename();

        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(filename)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );

        return "http://localhost:9000/" + bucket + "/" + filename;
    }

    public byte[] getAvatar(String avatarUrl) throws Exception {
        String objectName = avatarUrl.substring(avatarUrl.indexOf(bucket + "/") + bucket.length() + 1);

        try (InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .build())) {
            return stream.readAllBytes();
        }
    }
}