package com.example.project.repository;


import com.example.project.entity.Subscriptions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubscriptionsRepository extends JpaRepository<Subscriptions, UUID> {
    List<Subscriptions> findByOwnerUserId(UUID ownerUserId);
    long countByOwnerUserId(UUID ownerUserId);
    boolean existsByOwnerUserIdAndFollowingUserId(UUID ownerUserId, UUID followingUserId);
    void deleteByOwnerUserIdAndFollowingUserId(UUID ownerUserId, UUID followingUserId);
}
