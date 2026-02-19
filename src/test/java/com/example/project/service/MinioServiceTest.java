package com.example.project.service;


import io.minio.*;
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

    // ---------- Тесты на ошибки инициализации ----------

    @Test
    void testInit_throwsException() throws Exception {
        when(minioClient.bucketExists(any(BucketExistsArgs.class)))
                .thenThrow(new RuntimeException("Connection failed"));

        assertThrows(RuntimeException.class, () -> minioService.init());
    }

    // ---------- Тесты на загрузку аватара (Ошибки) ----------

    @Test
    void testUploadAvatar_minioThrowsException() throws Exception {
        UUID userId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile(
                "file", "avatar.png", "image/png", "data".getBytes()
        );
        when(minioClient.putObject(any(PutObjectArgs.class)))
                .thenThrow(new RuntimeException("Minio storage error"));

        assertThrows(RuntimeException.class,
                () -> minioService.uploadAvatar(file, userId));
    }

    @Test
    void testUploadAvatar_nullContentType() {
        UUID userId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile(
                "file", "avatar.png", null, "data".getBytes()
        );
        assertThrows(NullPointerException.class,
                () -> minioService.uploadAvatar(file, userId));
    }

    @Test
    void testUploadAvatar_emptyFilename() throws Exception {
        UUID userId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile(
                "file", "", "image/png", "data".getBytes()
        );

        String url = minioService.uploadAvatar(file, userId);
        assertTrue(url.contains("avatars/" + userId + "_"));
        verify(minioClient).putObject(any(PutObjectArgs.class));
    }

    // ---------- Тесты на логику формирования пути ----------

    @Test
    void testUploadAvatar_verifyCorrectFilename() throws Exception {
        UUID userId = UUID.randomUUID();
        String originalName = "my_photo.jpg";
        MockMultipartFile file = new MockMultipartFile(
                "file", originalName, "image/jpeg", "content".getBytes()
        );

        minioService.uploadAvatar(file, userId);

        ArgumentCaptor<PutObjectArgs> captor = ArgumentCaptor.forClass(PutObjectArgs.class);
        verify(minioClient).putObject(captor.capture());

        assertEquals("avatars/" + userId + "_" + originalName, captor.getValue().object());
        assertEquals("test-bucket", captor.getValue().bucket());
    }

    @Test
    void getAvatar_success() throws Exception {
        String url = "http://localhost/test-bucket/avatars/file.png";
        byte[] expected = "image-data".getBytes();

        GetObjectResponse response = mock(GetObjectResponse.class);
        when(response.readAllBytes()).thenReturn(expected);

        when(minioClient.getObject(any())).thenReturn(response);

        byte[] result = minioService.getAvatar(url);

        assertArrayEquals(expected, result);
        verify(minioClient).getObject(any());
    }



    @Test
    void getAvatar_correctObjectNameExtracted() throws Exception {
        String url = "http://localhost/test-bucket/avatars/user1.png";

        GetObjectResponse response = mock(GetObjectResponse.class);
        when(response.readAllBytes()).thenReturn(new byte[]{1});

        ArgumentCaptor<GetObjectArgs> captor = ArgumentCaptor.forClass(GetObjectArgs.class);
        when(minioClient.getObject(captor.capture())).thenReturn(response);

        minioService.getAvatar(url);

        assertEquals("avatars/user1.png", captor.getValue().object());
        assertEquals("test-bucket", captor.getValue().bucket());
    }



    @Test
    void getAvatar_minioThrowsException() throws Exception {
        String url = "http://localhost/test-bucket/file.png";

        when(minioClient.getObject(any()))
                .thenThrow(new RuntimeException("Minio error"));

        assertThrows(RuntimeException.class,
                () -> minioService.getAvatar(url));
    }


    @Test
    void getAvatar_emptyFile() throws Exception {
        String url = "http://localhost/test-bucket/file.png";

        GetObjectResponse response = mock(GetObjectResponse.class);
        when(response.readAllBytes()).thenReturn(new byte[0]);

        when(minioClient.getObject(any())).thenReturn(response);

        byte[] result = minioService.getAvatar(url);

        assertEquals(0, result.length);
    }


    @Test
    void getAvatar_nestedPath() throws Exception {
        String url = "http://localhost/test-bucket/avatars/users/123/photo.jpg";

        GetObjectResponse response = mock(GetObjectResponse.class);
        when(response.readAllBytes()).thenReturn(new byte[]{5});

        ArgumentCaptor<GetObjectArgs> captor = ArgumentCaptor.forClass(GetObjectArgs.class);
        when(minioClient.getObject(captor.capture())).thenReturn(response);

        minioService.getAvatar(url);

        assertEquals("avatars/users/123/photo.jpg", captor.getValue().object());
    }

}

