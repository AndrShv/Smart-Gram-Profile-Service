package com.example.project.service;

import com.example.project.client.AuthClient;
import com.example.project.dto.ProfileDTO;
import com.example.project.dto.UserResponseDTO;
import com.example.project.entity.Profile;
import com.example.project.enums.Countries;
import com.example.project.enums.Genders;
import com.example.project.enums.RelationsStatus;
import com.example.project.exceptions.UserNotFoundByIdException;
import com.example.project.mappers.ProfileMapper;
import com.example.project.repository.ProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private ProfileMapper profileMapper;

    @Mock
    private AuthClient authClient;

    @InjectMocks
    private ProfileServiceImpl profileService;

    // ---------------- CREATE PROFILE ----------------

    @Test
    void createProfile_success() {
        ProfileDTO dto = ProfileDTO.builder()
                .name("John")
                .surname("Doe")
                .birthDate("2005-05-10")
                .location(String.valueOf(Countries.BELGIUM))
                .relationStatus(RelationsStatus.SINGLE)
                .gender(Genders.MALE)
                .followersIds(0)
                .followingIds(0)
                .postsIds(0)
                .build();

        UUID userId = UUID.randomUUID();

        when(authClient.getCurrentUser())
                .thenReturn(UserResponseDTO.builder()
                        .id(userId.toString())
                        .email("john@mail.com")
                        .build());

        when(profileRepository.existsByUserId(userId))
                .thenReturn(false);

        Profile savedProfile = Profile.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .name("John")
                .surname("Doe")
                .build();

        when(profileRepository.save(any(Profile.class)))
                .thenReturn(savedProfile);

        Profile result = profileService.createProfile(dto);

        assertNotNull(result);
        assertEquals(userId, result.getUserId());

        verify(authClient).getCurrentUser();
        verify(profileRepository).save(any(Profile.class));
    }

    @Test
    void createProfile_profileAlreadyExists() {
        UUID userId = UUID.randomUUID();

        when(authClient.getCurrentUser())
                .thenReturn(UserResponseDTO.builder()
                        .id(userId.toString())
                        .build());

        when(profileRepository.existsByUserId(userId))
                .thenReturn(true);

        ProfileDTO dto = new ProfileDTO();

        assertThrows(IllegalStateException.class,
                () -> profileService.createProfile(dto));

        verify(profileRepository, never()).save(any());
    }

    // ---------------- GET PROFILE ----------------

    @Test
    void getProfileById_success() {
        UUID id = UUID.randomUUID();

        Profile profile = Profile.builder()
                .id(id)
                .name("Alex")
                .build();

        when(profileRepository.findById(id))
                .thenReturn(Optional.of(profile));

        Profile result = profileService.getProfileById(id);

        assertEquals(id, result.getId());
    }

    @Test
    void getProfileById_notFound() {
        UUID id = UUID.randomUUID();

        when(profileRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(UserNotFoundByIdException.class,
                () -> profileService.getProfileById(id));
    }

    // ---------------- GET ALL ----------------

    @Test
    void getAllProfiles_success() {
        Profile profile = Profile.builder().build();
        ProfileDTO dto = ProfileDTO.builder().build();

        when(profileRepository.findAll())
                .thenReturn(List.of(profile));

        when(profileMapper.toDto(profile))
                .thenReturn(dto);

        List<ProfileDTO> result = profileService.getAllProfiles();

        assertEquals(1, result.size());
        verify(profileMapper).toDto(profile);
    }

    // ---------------- DELETE ----------------

    @Test
    void deleteProfile_success() {
        UUID id = UUID.randomUUID();

        when(profileRepository.existsById(id))
                .thenReturn(true);

        profileService.deleteProfile(id);

        verify(profileRepository).deleteById(id);
    }

    @Test
    void deleteProfile_notFound() {
        UUID id = UUID.randomUUID();

        when(profileRepository.existsById(id))
                .thenReturn(false);

        assertThrows(UserNotFoundByIdException.class,
                () -> profileService.deleteProfile(id));
    }
}

