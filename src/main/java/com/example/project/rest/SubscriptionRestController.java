package com.example.project.rest;

import com.example.project.dto.SubscriberDTO;
import com.example.project.dto.SubscriptionDTO;
import com.example.project.exceptions.UnauthorizedException;
import com.example.project.service.SubscriptionServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionRestController {

    private final SubscriptionServiceImpl subscriptionService;

    @PostMapping("/{targetUserId}/subscribe")
    public ResponseEntity<Void> subscribe(@PathVariable UUID targetUserId) {
        UUID currentUserId = getCurrentUserId();
        subscriptionService.subscribe(currentUserId, targetUserId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{targetUserId}/unsubscribe")
    public ResponseEntity<Void> unsubscribe(@PathVariable UUID targetUserId) {
        UUID currentUserId = getCurrentUserId();
        subscriptionService.unsubscribe(currentUserId, targetUserId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<List<SubscriberDTO>> getFollowers(@PathVariable UUID userId) {
        return ResponseEntity.ok(subscriptionService.getFollowers(userId));
    }

    @GetMapping("/{userId}/followings")
    public ResponseEntity<List<SubscriptionDTO>> getFollowings(@PathVariable UUID userId) {
        return ResponseEntity.ok(subscriptionService.getFollowings(userId));
    }

    @GetMapping("/{targetUserId}/is-subscribed")
    public ResponseEntity<Boolean> isSubscribed(@PathVariable UUID targetUserId) {
        UUID currentUserId = getCurrentUserId();
        return ResponseEntity.ok(subscriptionService.isSubscribed(currentUserId, targetUserId));
    }

    @GetMapping("/{userId}/followers/count")
    public ResponseEntity<Long> getFollowersCount(@PathVariable UUID userId) {
        return ResponseEntity.ok(subscriptionService.getFollowersCount(userId));
    }

    @GetMapping("/{userId}/followings/count")
    public ResponseEntity<Long> getFollowingsCount(@PathVariable UUID userId) {
        return ResponseEntity.ok(subscriptionService.getFollowingsCount(userId));
    }

    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Пользователь не авторизован");
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (Exception e) {
            throw new UnauthorizedException("Пользователь не авторизован");
        }
    }
}
