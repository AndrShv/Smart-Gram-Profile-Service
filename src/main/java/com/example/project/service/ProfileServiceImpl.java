package com.example.project.service;

import com.example.project.client.AuthClient;
import com.example.project.dto.ProfileDTO;
import com.example.project.dto.UserResponseDTO;
import com.example.project.entity.Profile;
import com.example.project.enums.Countries;
import com.example.project.enums.Genders;
import com.example.project.event.NotificationMessage;
import com.example.project.exceptions.ProfileAlreadyExistedException;
import com.example.project.exceptions.UserNotFoundByIdException;
import com.example.project.interfaces.ProfileAdditionalService;
import com.example.project.interfaces.ProfileCrudService;
import com.example.project.interfaces.ProfileStatsService;
import com.example.project.mappers.ProfileMapper;
import com.example.project.metrics.ProfileMetricsService;
import com.example.project.metrics.ProfilePerformanceMetricsService;
import com.example.project.repository.ProfileRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@Builder
@AllArgsConstructor
public class ProfileServiceImpl implements ProfileCrudService, ProfileAdditionalService, ProfileStatsService {

    private final ProfileRepository profileRepository;
    private final ProfileMapper profileMapper;
    private final AuthClient authClient;
    private final NotificationProducer notificationProducer;
    private final ProfileMetricsService profileMetrics;
    private final ProfilePerformanceMetricsService performanceMetrics;

    @Override
    public List<ProfileDTO> getAllProfiles() {
        log.info("Получение всех профилей");
        List<ProfileDTO> profiles = profileRepository.findAll()
                .stream()
                .map(profileMapper::toDto)
                .collect(Collectors.toList());
        log.info("✅ Успешно получено {} профилей", profiles.size());
        return profiles;
    }

    @Override
    public Profile getProfileById(UUID id) throws Exception {
        log.info("Получение профиля с ID: {}", id);
        return performanceMetrics.getProfileTimer().recordCallable(() -> {
            Profile profile = profileRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("❌ Профиль с ID: {} не найден", id);
                        return new UserNotFoundByIdException("Профиль с ID " + id + " не найден");
                    });
            log.info("✅ Профиль с ID: {} успешно получен", id);
            return profile;
        });
    }

    @Override
    @Transactional
    public Profile createProfile(ProfileDTO profileDTO) throws Exception {
        log.info("Создание профиля для пользователя");

        return performanceMetrics.createProfileTimer().recordCallable(() -> {
            UserResponseDTO currentUser = authClient.getCurrentUser();
            UUID userId = UUID.fromString(currentUser.getId());

            if (profileRepository.existsByUserId(userId)) {
                profileMetrics.incrementAlreadyExisted();
                throw new ProfileAlreadyExistedException("Профиль уже существует для пользователя " + userId);
            }

            return profileRepository.findByUserId(userId).orElseGet(() -> {
                Profile profile = Profile.builder()
                        .userId(userId)
                        .name(profileDTO.getName())
                        .surname(profileDTO.getSurname())
                        .bioDescription(profileDTO.getBioDescription())
                        .location(Countries.valueOf(profileDTO.getLocation()))
                        .birthDate(LocalDate.parse(profileDTO.getBirthDate()))
                        .relationStatus(profileDTO.getRelationStatus())
                        .avatarUrl(profileDTO.getAvatarUrl())
                        .gender(profileDTO.getGender())
                        .build();

                Profile savedProfile = profileRepository.save(profile);
                log.info("✅ Профиль с ID: {} успешно создан", savedProfile.getId());

                profileMetrics.incrementCreated();

                notificationProducer.sendProfileCreated(
                        savedProfile.getId().toString(),
                        currentUser.getId(),
                        currentUser.getUsername()
                );
                log.info("Отправка уведомления о создании профиля для пользователя с ID: {}", currentUser.getId());

                return savedProfile;
            });
        });
    }

    @Override
    public Profile updateProfile(UUID id, Profile profile) throws Exception {
        log.info("Обновление профиля с ID: {}", id);

        return performanceMetrics.updateProfileTimer().recordCallable(() -> {
            Profile existingProfile = profileRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("❌ Профиль с ID: {} не найден для обновления", id);
                        return new UserNotFoundByIdException("Профиль с ID " + id + " не найден");
                    });

            existingProfile.setName(profile.getName());
            existingProfile.setSurname(profile.getSurname());
            existingProfile.setBioDescription(profile.getBioDescription());
            existingProfile.setLocation(profile.getLocation());
            existingProfile.setBirthDate(profile.getBirthDate());
            existingProfile.setRelationStatus(profile.getRelationStatus());
            existingProfile.setAvatarUrl(profile.getAvatarUrl());
            existingProfile.setGender(profile.getGender());

            Profile updatedProfile = profileRepository.save(existingProfile);
            log.info("✅ Профиль с ID: {} успешно обновлен", id);

            profileMetrics.incrementUpdated();

            return updatedProfile;
        });
    }

    @Override
    public void deleteProfile(UUID id) {
        log.info("Удаление профиля с ID: {}", id);

        if (!profileRepository.existsById(id)) {
            log.warn("❌ Профиль с ID: {} не найден для удаления", id);
            throw new UserNotFoundByIdException("Профиль с ID " + id + " не найден");
        }
        profileRepository.deleteById(id);
        profileMetrics.incrementDeleted();

        log.info("✅ Профиль с ID: {} успешно удален", id);
    }

    @Override
    public Profile getProfileByUserId(UUID userId) {
        log.info("Получение профиля по userId: {}", userId);
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("❌ Профиль с userId: {} не найден", userId);
                    return new UserNotFoundByIdException("Профиль с userId " + userId + " не найден");
                });
    }

    @Override
    public List<ProfileDTO> getProfilesByGender(Genders gender) {
        log.info("Получение профилей с полом: {}", gender);
        List<ProfileDTO> profiles = profileRepository.findAll()
                .stream()
                .filter(p -> p.getGender() == gender)
                .map(profileMapper::toDto)
                .collect(Collectors.toList());
        log.info("✅ Найдено {} профилей с полом {}", profiles.size(), gender);
        return profiles;
    }

    @Override
    public List<ProfileDTO> searchProfiles(String query) {
        String lowerQuery = query.toLowerCase().trim();
        return profileRepository.findAll()
                .stream()
                .filter(p -> {
                    String fullName = (p.getName() + " " + p.getSurname()).toLowerCase();
                    String reverseName = (p.getSurname() + " " + p.getName()).toLowerCase();
                    return p.getName().toLowerCase().contains(lowerQuery)
                            || p.getSurname().toLowerCase().contains(lowerQuery)
                            || fullName.contains(lowerQuery)
                            || reverseName.contains(lowerQuery)
                            || (p.getBioDescription() != null
                            && p.getBioDescription().toLowerCase().contains(lowerQuery));
                })
                .map(profileMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public long countProfiles() {
        long count = profileRepository.count();
        log.info("Общее количество профилей: {}", count);
        return count;
    }
}