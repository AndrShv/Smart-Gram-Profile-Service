package com.example.project.rest;

import com.example.project.dto.NotificationDTO;
import com.example.project.entity.Notification;
import com.example.project.interfaces.NotificationCrudService;
import com.example.project.mappers.NotificationMapper;
import com.example.project.repository.NotificationRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationRestController {

    private final NotificationCrudService notificationService;
    private final NotificationMapper notificationMapper;
    @GetMapping("/my")
    public ResponseEntity<List<NotificationDTO>> myNotifications() {

        List<Notification> list = notificationService.getCurrentUserNotifications();

        return ResponseEntity.ok(
                list.stream().map(notificationMapper::toDto).toList()
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<NotificationDTO> getById(@PathVariable UUID id) {

        log.info("REST: получение уведомления {}", id);

        Notification notification = notificationService.getNotificationById(id);
        return ResponseEntity.ok(notificationMapper.toDto(notification));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {

        log.info("REST: удаление уведомления {}", id);

        notificationService.deleteNotificationById(id);
        return ResponseEntity.noContent().build();
    }



}
