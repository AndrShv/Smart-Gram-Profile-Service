package com.example.project.service;


import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.mock.web.MockMultipartFile;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MinioServiceTest {

    @Mock
    private MinioClient minioClient;

    @InjectMocks
    private MinioService minioService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        minioService.bucket = "test-bucket";
    }

    @Test
    void testInitBucketExists() throws Exception {
        when(minioClient.bucketExists(any(BucketExistsArgs.class))).thenReturn(true);
        minioService.init();
        verify(minioClient, never()).makeBucket(any(MakeBucketArgs.class));
    }

    @Test
    void testInitBucketNotExists() throws Exception {
        when(minioClient.bucketExists(any(BucketExistsArgs.class))).thenReturn(false);
        minioService.init();
        verify(minioClient, times(1)).makeBucket(any(MakeBucketArgs.class));
    }

    @Test
    void testUploadAvatarValidPng() throws Exception {
        UUID userId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile(
                "file", "avatar.png", "image/png", "data".getBytes()
        );
        String url = minioService.uploadAvatar(file, userId);

        assertTrue(url.contains("avatars/" + userId));
        assertTrue(url.endsWith("avatar.png"));

        verify(minioClient, times(1)).putObject(any(PutObjectArgs.class));
    }

    @Test
    void testUploadAvatarInvalidType() {
        UUID userId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile(
                "file", "file.txt", "text/plain", "data".getBytes()
        );

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> minioService.uploadAvatar(file, userId));

        assertEquals("Only PNG/JPG allowed", exception.getMessage());
    }

    @Test
    void testUploadAvatarValidJpeg() throws Exception {
        UUID userId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile(
                "file", "avatar.jpg", "image/jpeg", "data".getBytes()
        );

        String url = minioService.uploadAvatar(file, userId);

        assertTrue(url.contains("avatars/" + userId));
        assertTrue(url.endsWith("avatar.jpg"));
        verify(minioClient, times(1)).putObject(any(PutObjectArgs.class));
    }
}

