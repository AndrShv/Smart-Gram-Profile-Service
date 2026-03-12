package com.example.project.rest;

import com.example.project.dto.ProfileDTO;
import com.example.project.entity.Profile;
import com.example.project.enums.Genders;
import com.example.project.mappers.ProfileMapper;
import com.example.project.metrics.ProfileApiMetricsService;
import com.example.project.service.MinioService;
import com.example.project.service.ProfileServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileRestController {

    private final MinioService minioService;
    private final ProfileServiceImpl profileService;
    private final ProfileMapper profileMapper;
    private final ProfileApiMetricsService apiMetrics;

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProfileDTO>> getAllProfiles() {
        log.info("Получение всех профилей через REST контроллер");
        apiMetrics.getRequest();
        return ResponseEntity.ok(profileService.getAllProfiles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileDTO> getProfileById(@PathVariable UUID id) throws Exception {
        log.info("Получение профиля с ID: {} через REST контроллер", id);
        apiMetrics.getRequest();
        Profile profile = profileService.getProfileById(id);
        return ResponseEntity.ok(profileMapper.toDto(profile));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ProfileDTO> getProfileByUserId(@PathVariable UUID userId) {
        log.info("Получение профиля с UserID: {} через REST контроллер", userId);
        apiMetrics.getRequest();
        Profile profile = profileService.getProfileByUserId(userId);
        return ResponseEntity.ok(profileMapper.toDto(profile));
    }

    @PostMapping
    public ResponseEntity<ProfileDTO> createProfile(@RequestBody @Valid ProfileDTO profileDTO) throws Exception {
        log.info("Создание нового профиля через REST контроллер");
        apiMetrics.createRequest();
        Profile profile = profileService.createProfile(profileDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(profileMapper.toDto(profile));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfileDTO> updateProfile(
            @PathVariable UUID id,
            @RequestBody @Valid ProfileDTO profileDTO) throws Exception {
        log.info("Обновление профиля с ID: {} через REST контроллер", id);
        apiMetrics.updateRequest();
        Profile profile = profileMapper.toEntity(profileDTO);
        Profile updatedProfile = profileService.updateProfile(id, profile);
        return ResponseEntity.ok(profileMapper.toDto(updatedProfile));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProfile(@PathVariable UUID id) {
        apiMetrics.deleteRequest();
        profileService.deleteProfile(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/gender/{gender}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProfileDTO>> getProfilesByGender(@PathVariable Genders gender) {
        log.info("Получение профилей по полу: {} через REST контроллер", gender);
        apiMetrics.getRequest();
        return ResponseEntity.ok(profileService.getProfilesByGender(gender));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProfileDTO>> searchProfiles(@RequestParam String query) {
        log.info("Поиск профилей по запросу: {} через REST контроллер", query);
        apiMetrics.getRequest();
        return ResponseEntity.ok(profileService.searchProfiles(query));
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> countProfiles() {
        log.info("Получение общего количества профилей через REST контроллер");
        apiMetrics.getRequest();
        return ResponseEntity.ok(profileService.countProfiles());
    }

    @PostMapping("/{id}/avatar")
    public ResponseEntity<?> uploadAvatar(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file) throws Exception {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty");
        }
        apiMetrics.uploadAvatarRequest();
        Profile profile = profileService.getProfileById(id);
        String avatarUrl = minioService.uploadAvatar(file, profile.getUserId());
        profile.setAvatarUrl(avatarUrl);
        profileService.updateProfile(id, profile);
        return ResponseEntity.ok(Map.of("avatarUrl", avatarUrl));
    }

    @GetMapping("/{id}/avatar")
    public ResponseEntity<byte[]> getAvatar(@PathVariable UUID id) {
        try {
            apiMetrics.getRequest();
            Profile profile = profileService.getProfileById(id);
            String avatarUrl = profile.getAvatarUrl();
            if (avatarUrl == null || avatarUrl.isBlank()) {
                return ResponseEntity.notFound().build();
            }
            byte[] imageBytes = minioService.getAvatar(avatarUrl);
            String contentType = avatarUrl.contains(".png") ? "image/png" : "image/jpeg";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                    .body(imageBytes);
        } catch (Exception e) {
            log.error("Ошибка получения аватара {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}