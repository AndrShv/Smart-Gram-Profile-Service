package com.example.project.service;

import com.example.project.dto.SubscriberDTO;
import com.example.project.dto.SubscriptionDTO;
import com.example.project.entity.Subscriber;
import com.example.project.entity.Subscriptions;
import com.example.project.exceptions.AlreadySubscribedException;
import com.example.project.interfaces.SubscriptionService;
import com.example.project.metrics.SubscriptionMetricsService;
import com.example.project.repository.SubscriberRepository;
import com.example.project.repository.SubscriptionsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriberRepository subscriberRepository;
    private final SubscriptionsRepository subscriptionsRepository;
    private final NotificationProducer notificationProducer;
    private final SubscriptionMetricsService subscriptionMetrics;

    @Override
    public void subscribe(UUID subscriberId, UUID targetUserId) {
        if (subscriberId.equals(targetUserId)) {
            throw new RuntimeException("Нельзя подписаться на себя");
        }
        if (subscriberRepository.existsByTargetUserIdAndSubscriberUserId(targetUserId, subscriberId)) {
            subscriptionMetrics.incrementAlreadySubscribed();
            throw new AlreadySubscribedException("Вы уже подписаны на этого пользователя");
        }

        Subscriber subscriber = Subscriber.builder()
                .targetUserId(targetUserId)
                .subscriberUserId(subscriberId)
                .createdAt(LocalDateTime.now())
                .build();
        subscriberRepository.save(subscriber);

        Subscriptions subscription = Subscriptions.builder()
                .ownerUserId(subscriberId)
                .followingUserId(targetUserId)
                .createdAt(LocalDateTime.now())
                .build();
        subscriptionsRepository.save(subscription);

        subscriptionMetrics.incrementSubscribed();

        notificationProducer.sendProfileFollowed(
                targetUserId.toString(),
                subscriberId.toString(),
                targetUserId.toString(),
                "Пользователь " + subscriberId
        );

        log.info("Пользователь {} подписался на {}", subscriberId, targetUserId);
    }

    @Override
    public void unsubscribe(UUID subscriberId, UUID targetUserId) {
        if (!subscriberRepository.existsByTargetUserIdAndSubscriberUserId(targetUserId, subscriberId)) {
            throw new RuntimeException("Вы не подписаны на этого пользователя");
        }

        subscriberRepository.deleteByTargetUserIdAndSubscriberUserId(targetUserId, subscriberId);
        subscriptionsRepository.deleteByOwnerUserIdAndFollowingUserId(subscriberId, targetUserId);

        subscriptionMetrics.incrementUnsubscribed();

        log.info("Пользователь {} отписался от {}", subscriberId, targetUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriberDTO> getFollowers(UUID userId) {
        return subscriberRepository.findByTargetUserId(userId).stream()
                .map(s -> SubscriberDTO.builder()
                        .id(s.getId())
                        .targetUserId(s.getTargetUserId())
                        .subscriberUserId(s.getSubscriberUserId())
                        .createdAt(s.getCreatedAt())
                        .build())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionDTO> getFollowings(UUID userId) {
        return subscriptionsRepository.findByOwnerUserId(userId).stream()
                .map(s -> SubscriptionDTO.builder()
                        .id(s.getId())
                        .ownerUserId(s.getOwnerUserId())
                        .followingUserId(s.getFollowingUserId())
                        .createdAt(s.getCreatedAt())
                        .build())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getFollowersCount(UUID userId) {
        return subscriberRepository.countByTargetUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public long getFollowingsCount(UUID userId) {
        return subscriptionsRepository.countByOwnerUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSubscribed(UUID subscriberId, UUID targetUserId) {
        return subscriberRepository.existsByTargetUserIdAndSubscriberUserId(targetUserId, subscriberId);
    }
}