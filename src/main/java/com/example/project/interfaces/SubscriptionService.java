package com.example.project.interfaces;

import com.example.project.dto.SubscriberDTO;
import com.example.project.dto.SubscriptionDTO;

import java.util.List;
import java.util.UUID;

public interface SubscriptionService {
    void subscribe(UUID subscriberId, UUID targetUserId);

    void unsubscribe(UUID subscriberId, UUID targetUserId);

    List<SubscriberDTO> getFollowers(UUID userId);

    List<SubscriptionDTO> getFollowings(UUID userId);

    long getFollowersCount(UUID userId);

    long getFollowingsCount(UUID userId);

    boolean isSubscribed(UUID subscriberId, UUID targetUserId);
}
