package com.example.project.service;

import com.example.project.event.NotificationMessage;
import com.example.project.enums.NotificationType;
import com.example.project.metrics.ProfileRabbitMetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationProducer {

    private final TopicExchange notificationExchange;
    private final RabbitTemplate rabbitTemplate;
    private final ProfileRabbitMetricsService rabbitMetrics;

    public void sendProfileCreated(String profileId, String actorId, String username) {
        send(NotificationMessage.builder()
                .type(NotificationType.PROFILE_CREATED)
                .entityId(profileId)
                .actorId(actorId)
                .recipientId(actorId)
                .username(username)
                .message("Добро пожаловать в SmartGram, " + username + "!")
                .createdAt(LocalDateTime.now())
                .build());
    }

    public void sendProfileFollowed(String profileId, String actorId,
                                    String recipientId, String username) {
        send(NotificationMessage.builder()
                .type(NotificationType.PROFILE_FOLLOWED)
                .entityId(profileId)
                .actorId(actorId)
                .recipientId(recipientId)
                .username(username)
                .message(username + " подписался на вас")
                .createdAt(LocalDateTime.now())
                .build());
    }

    private void send(NotificationMessage msg) {
        rabbitTemplate.convertAndSend(
                String.valueOf(notificationExchange.getName()),
                "notification." + msg.getType().name().toLowerCase(),
                msg
        );
        rabbitMetrics.increment();
        log.info("Notification sent → type={} entityId={} recipient={}",
                msg.getType(), msg.getEntityId(), msg.getRecipientId());
    }
}