package com.example.project.service;

import com.example.project.client.AuthClient;
import com.example.project.dto.UserResponseDTO;
import com.example.project.entity.Notification;
import com.example.project.exceptions.UnauthorizedException;
import com.example.project.interfaces.NotificationCrudService;
import com.example.project.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationCrudService {
    private final NotificationRepository notificationRepository;
    private final AuthClient authClient;



    @Override
    public void deleteNotificationById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Notification id must not be null");
        }

        log.info("Удаление уведомления с ID: {}", id);

        if (!notificationRepository.existsById(id)) {
            throw new RuntimeException("Notification not found with id: " + id);
        }

        notificationRepository.deleteById(id);

        log.info("Уведомление с ID {} успешно удалено", id);
    }
    @Override
    public Notification getNotificationById(UUID id) {
        log.info("Получение уведомления с ID: {}", id);
        return notificationRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Уведомление с ID {} не найдено", id);
                    return new RuntimeException("Notification not found with ID: " + id);
                });
    }

    @Override
    public List<Notification> getCurrentUserNotifications() {

        log.info("Получение уведомлений текущего пользователя");

        UserResponseDTO currentUser = authClient.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            throw new UnauthorizedException("Не удалось определить пользователя");
        }

        UUID userId;
        try {
            userId = UUID.fromString(currentUser.getId());
        } catch (Exception e) {
            throw new UnauthorizedException("Некорректный ID пользователя");
        }

        List<Notification> notifications = notificationRepository.findByUserId(userId);

        log.debug("Найдено {} уведомлений для пользователя {}", notifications.size(), userId);

        return notifications;
    }
    @Override
    public void saveBatchInternal(List<Notification> notifications) {
        if (notifications == null || notifications.isEmpty()) {
            log.warn("saveBatchInternal called with empty list");
            return;
        }

        notificationRepository.saveAll(notifications);
        log.info("Saved {} notifications", notifications.size());
    }
}
