package com.example.project.service;


import com.example.project.dto.SubscriberDTO;
import com.example.project.dto.SubscriptionDTO;
import com.example.project.entity.Subscriber;
import com.example.project.entity.Subscriptions;
import com.example.project.repository.SubscriberRepository;
import com.example.project.repository.SubscriptionsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceImplTest {

    @Mock
    private SubscriberRepository subscriberRepository;

    @Mock
    private SubscriptionsRepository subscriptionsRepository;

    @InjectMocks
    private SubscriptionServiceImpl subscriptionService;

    @Mock
    private NotificationProducer notificationProducer;

    private UUID userId;
    private UUID targetId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        targetId = UUID.randomUUID();
    }

    // ======================
    // subscribe()
    // ======================

    @Test
    void subscribe_success() {
        when(subscriberRepository.existsByTargetUserIdAndSubscriberUserId(targetId, userId))
                .thenReturn(false);

        subscriptionService.subscribe(userId, targetId);

        verify(subscriberRepository).save(any(Subscriber.class));
        verify(subscriptionsRepository).save(any(Subscriptions.class));
    }

    @Test
    void subscribe_toSelf_throws() {
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> subscriptionService.subscribe(userId, userId));
        assertEquals("Нельзя подписаться на себя", ex.getMessage());
    }

    @Test
    void subscribe_alreadySubscribed_throws() {
        when(subscriberRepository.existsByTargetUserIdAndSubscriberUserId(targetId, userId))
                .thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> subscriptionService.subscribe(userId, targetId));
        assertEquals("Вы уже подписаны на этого пользователя", ex.getMessage());
    }

    // ======================
    // unsubscribe()
    // ======================

    @Test
    void unsubscribe_success() {
        when(subscriberRepository.existsByTargetUserIdAndSubscriberUserId(targetId, userId))
                .thenReturn(true);

        subscriptionService.unsubscribe(userId, targetId);

        verify(subscriberRepository).deleteByTargetUserIdAndSubscriberUserId(targetId, userId);
        verify(subscriptionsRepository).deleteByOwnerUserIdAndFollowingUserId(userId, targetId);
    }

    @Test
    void unsubscribe_notSubscribed_throws() {
        when(subscriberRepository.existsByTargetUserIdAndSubscriberUserId(targetId, userId))
                .thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> subscriptionService.unsubscribe(userId, targetId));
        assertEquals("Вы не подписаны на этого пользователя", ex.getMessage());
    }

    // ======================
    // getFollowers()
    // ======================

    @Test
    void getFollowers_returnsList() {
        Subscriber s = Subscriber.builder()
                .id(UUID.randomUUID())
                .targetUserId(targetId)
                .subscriberUserId(userId)
                .createdAt(LocalDateTime.now())
                .build();

        when(subscriberRepository.findByTargetUserId(targetId))
                .thenReturn(List.of(s));

        List<SubscriberDTO> result = subscriptionService.getFollowers(targetId);

        assertEquals(1, result.size());
        assertEquals(s.getId(), result.get(0).getId());
    }

    @Test
    void getFollowers_emptyList() {
        when(subscriberRepository.findByTargetUserId(targetId)).thenReturn(List.of());

        List<SubscriberDTO> result = subscriptionService.getFollowers(targetId);
        assertTrue(result.isEmpty());
    }

    // ======================
    // getFollowings()
    // ======================

    @Test
    void getFollowings_returnsList() {
        Subscriptions s = Subscriptions.builder()
                .id(UUID.randomUUID())
                .ownerUserId(userId)
                .followingUserId(targetId)
                .createdAt(LocalDateTime.now())
                .build();

        when(subscriptionsRepository.findByOwnerUserId(userId))
                .thenReturn(List.of(s));

        List<SubscriptionDTO> result = subscriptionService.getFollowings(userId);

        assertEquals(1, result.size());
        assertEquals(s.getId(), result.get(0).getId());
    }

    @Test
    void getFollowings_emptyList() {
        when(subscriptionsRepository.findByOwnerUserId(userId)).thenReturn(List.of());

        List<SubscriptionDTO> result = subscriptionService.getFollowings(userId);
        assertTrue(result.isEmpty());
    }

    // ======================
    // getFollowersCount() & getFollowingsCount()
    // ======================

    @Test
    void getFollowersCount_returnsCount() {
        when(subscriberRepository.countByTargetUserId(targetId)).thenReturn(5L);

        long count = subscriptionService.getFollowersCount(targetId);
        assertEquals(5L, count);
    }

    @Test
    void getFollowingsCount_returnsCount() {
        when(subscriptionsRepository.countByOwnerUserId(userId)).thenReturn(3L);

        long count = subscriptionService.getFollowingsCount(userId);
        assertEquals(3L, count);
    }

    // ======================
    // isSubscribed()
    // ======================

    @Test
    void isSubscribed_true() {
        when(subscriberRepository.existsByTargetUserIdAndSubscriberUserId(targetId, userId))
                .thenReturn(true);

        assertTrue(subscriptionService.isSubscribed(userId, targetId));
    }

    @Test
    void isSubscribed_false() {
        when(subscriberRepository.existsByTargetUserIdAndSubscriberUserId(targetId, userId))
                .thenReturn(false);

        assertFalse(subscriptionService.isSubscribed(userId, targetId));
    }
}
