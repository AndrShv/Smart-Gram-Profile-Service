package com.example.project.repository;


import com.example.project.entity.Subscriber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubscriberRepository extends JpaRepository<Subscriber, UUID> {
    List<Subscriber> findByTargetUserId(UUID targetUserId);

    long countByTargetUserId(UUID targetUserId);

    boolean existsByTargetUserIdAndSubscriberUserId(UUID targetUserId, UUID subscriberUserId);

    void deleteByTargetUserIdAndSubscriberUserId(UUID targetUserId, UUID subscriberUserId);
}