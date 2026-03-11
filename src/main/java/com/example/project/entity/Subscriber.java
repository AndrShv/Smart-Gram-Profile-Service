package com.example.project.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;
import jakarta.persistence.Entity;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "subscribers")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Subscriber {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", columnDefinition = "BINARY(16)", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "target_user_id", nullable = false)
    private UUID targetUserId;

    @Column(name = "subscriber_user_id", nullable = false)
    private UUID subscriberUserId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
