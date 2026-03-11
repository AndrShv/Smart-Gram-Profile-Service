package com.example.project.service;

import com.example.project.client.AuthClient;
import com.example.project.dto.UserResponseDTO;
import com.example.project.entity.Notification;
import com.example.project.exceptions.UnauthorizedException;
import com.example.project.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private AuthClient authClient;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    // =========================================================
    // deleteNotificationById
    // =========================================================

    @Test
    void deleteNotification_success() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.existsById(id)).thenReturn(true);
        doNothing().when(notificationRepository).deleteById(id);

        notificationService.deleteNotificationById(id);

        verify(notificationRepository).existsById(id);
        verify(notificationRepository).deleteById(id);
    }

    @Test
    void deleteNotification_repositoryThrows() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.existsById(id)).thenReturn(true);

        doThrow(new RuntimeException("DB error"))
                .when(notificationRepository)
                .deleteById(id);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> notificationService.deleteNotificationById(id));

        assertEquals("DB error", ex.getMessage());
    }
    @Test
    void deleteNotification_nullId() {
        assertThrows(IllegalArgumentException.class,
                () -> notificationService.deleteNotificationById(null));
    }

    @Test
    void deleteNotification_verifyCalledOnce() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.existsById(id)).thenReturn(true);

        notificationService.deleteNotificationById(id);

        verify(notificationRepository, times(1)).deleteById(id);
    }
    // =========================================================
    // getNotificationById
    // =========================================================

    @Test
    void getById_found() {
        UUID id = UUID.randomUUID();
        Notification notification = Notification.builder().id(id).build();

        when(notificationRepository.findById(id))
                .thenReturn(Optional.of(notification));

        Notification result = notificationService.getNotificationById(id);

        assertEquals(id, result.getId());
    }

    @Test
    void getById_notFound() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> notificationService.getNotificationById(id));
    }

    @Test
    void getById_repositoryThrows() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.findById(id))
                .thenThrow(new RuntimeException("DB failure"));

        assertThrows(RuntimeException.class,
                () -> notificationService.getNotificationById(id));
    }

    @Test
    void getById_nullId() {
        assertThrows(Exception.class,
                () -> notificationService.getNotificationById(null));
    }

    // =========================================================
    // getCurrentUserNotifications
    // =========================================================

    @Test
    void getCurrentUserNotifications_success() {
        UUID userId = UUID.randomUUID();

        UserResponseDTO dto = UserResponseDTO.builder()
                .id(userId.toString())
                .build();

        when(authClient.getCurrentUser()).thenReturn(dto);
        when(notificationRepository.findByUserId(userId))
                .thenReturn(List.of(new Notification(), new Notification()));

        List<Notification> result = notificationService.getCurrentUserNotifications();

        assertEquals(2, result.size());
    }

    @Test
    void getCurrentUserNotifications_nullUser() {
        when(authClient.getCurrentUser()).thenReturn(null);

        assertThrows(UnauthorizedException.class,
                () -> notificationService.getCurrentUserNotifications());
    }

    @Test
    void getCurrentUserNotifications_nullId() {
        UserResponseDTO dto = UserResponseDTO.builder()
                .id(null)
                .build();

        when(authClient.getCurrentUser()).thenReturn(dto);

        assertThrows(UnauthorizedException.class,
                () -> notificationService.getCurrentUserNotifications());
    }

    @Test
    void getCurrentUserNotifications_invalidUUID() {
        UserResponseDTO dto = UserResponseDTO.builder()
                .id("invalid-uuid")
                .build();

        when(authClient.getCurrentUser()).thenReturn(dto);

        assertThrows(UnauthorizedException.class,
                () -> notificationService.getCurrentUserNotifications());
    }

    @Test
    void getCurrentUserNotifications_repositoryReturnsEmpty() {
        UUID userId = UUID.randomUUID();

        UserResponseDTO dto = UserResponseDTO.builder()
                .id(userId.toString())
                .build();

        when(authClient.getCurrentUser()).thenReturn(dto);
        when(notificationRepository.findByUserId(userId))
                .thenReturn(List.of());

        List<Notification> result = notificationService.getCurrentUserNotifications();

        assertTrue(result.isEmpty());
    }

    // =========================================================
    // saveBatchInternal
    // =========================================================

    @Test
    void saveBatch_success() {
        List<Notification> list = List.of(new Notification(), new Notification());

        notificationService.saveBatchInternal(list);

        verify(notificationRepository).saveAll(list);
    }

    @Test
    void saveBatch_nullList() {
        notificationService.saveBatchInternal(null);

        verify(notificationRepository, never()).saveAll(any());
    }

    @Test
    void saveBatch_emptyList() {
        notificationService.saveBatchInternal(List.of());

        verify(notificationRepository, never()).saveAll(any());
    }

    @Test
    void saveBatch_repositoryThrows() {
        List<Notification> list = List.of(new Notification());

        doThrow(new RuntimeException("DB error"))
                .when(notificationRepository)
                .saveAll(list);

        assertThrows(RuntimeException.class,
                () -> notificationService.saveBatchInternal(list));
    }
}