package com.example.project.consumers;

import com.example.project.entity.Notification;
import com.example.project.event.PostCreatingNotifications;
import com.example.project.exceptions.NotificationException;
import com.example.project.exceptions.PostCreatingNotificationsReceivingException;
import com.example.project.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostCreatingEventConsumerImpl {
    private final NotificationRepository notificationRepository;

    @RabbitListener(queues = "profile.smart.gram.queue")
    public void handlePostCreatingEvent(PostCreatingNotifications event) {

        if (event == null) {
            throw new PostCreatingNotificationsReceivingException("Received null event");
        }
        if (event.getUsername() == null) {
            log.error("Получено некорректное событие: {}", event);
            return;
        }
        if (event.getSubscriberUserId() == null || event.getSubscriberUserId().isEmpty()) {
            log.warn("Нет подписчиков для уведомления, пропускаем event: {}", event);
            return;
        }
        log.info("Received postId from creating event: {}", event.getPostId());
        log.info("Received userId from creating event: {}", event.getUserId());
        log.info("Received username from creating event: {}", event.getUsername());

        List<Notification> list = event.getSubscriberUserId().stream()
                .map(id -> Notification.builder()
                        .userId(id)
                        .postId(event.getPostId())
                        .username(event.getUsername())
                        .createdAt(event.getCreatedAt())
                        .build())
                .toList();

        try {
            notificationRepository.saveAll(list);
        } catch (Exception e) {
            log.error("Failed to save notifications", e);
            throw new NotificationException("DB save failed");
        }
        log.info("Notifications created for {} subscribers", event.getSubscriberUserId().size());
    }
}
