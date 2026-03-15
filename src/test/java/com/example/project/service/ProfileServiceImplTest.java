package com.example.project.service;

import com.example.project.client.AuthClient;
import com.example.project.dto.ProfileDTO;
import com.example.project.dto.UserResponseDTO;
import com.example.project.entity.Profile;
import com.example.project.enums.Countries;
import com.example.project.enums.Genders;
import com.example.project.enums.RelationsStatus;
import com.example.project.exceptions.ProfileAlreadyExistedException;
import com.example.project.exceptions.UserNotFoundByIdException;
import com.example.project.mappers.ProfileMapper;
import com.example.project.repository.ProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Bean;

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


    @Mock
    private NotificationProducer notificationProducer;


    // ---------------- CREATE PROFILE ----------------

    @Test
    void createProfile_success() throws Exception {
        ProfileDTO dto = ProfileDTO.builder()
                .name("John")
                .surname("Doe")
                .birthDate("2005-05-10")
                .location(String.valueOf(Countries.BELGIUM))
                .relationStatus(RelationsStatus.SINGLE)
                .gender(Genders.MALE)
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
        dto.setLocation(String.valueOf(Countries.BELGIUM));
        dto.setName("Test");
        dto.setSurname("User");
        dto.setGender(Genders.MALE);

        assertThrows(ProfileAlreadyExistedException.class,
                () -> profileService.createProfile(dto));

        verify(profileRepository, never()).save(any());
    }

    // ---------------- GET PROFILE ----------------

    @Test
    void getProfileById_success() throws Exception {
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

    // ---------------- UPDATE PROFILE ----------------

    @Test
    void updateProfile_success() throws Exception {
        UUID id = UUID.randomUUID();
        Profile existingProfile = Profile.builder()
                .id(id)
                .name("Old Name")
                .build();

        Profile newDetails = Profile.builder()
                .name("New Name")
                .surname("New Surname")
                .location(Countries.FRANCE)
                .gender(Genders.FEMALE)
                .build();

        when(profileRepository.findById(id)).thenReturn(Optional.of(existingProfile));
        when(profileRepository.save(any(Profile.class))).thenAnswer(i -> i.getArguments()[0]);

        Profile result = profileService.updateProfile(id, newDetails);

        assertEquals("New Name", result.getName());
        assertEquals("New Surname", result.getSurname());
        assertEquals(Countries.FRANCE, result.getLocation());
        verify(profileRepository).save(existingProfile);
    }

    @Test
    void updateProfile_notFound() {
        UUID id = UUID.randomUUID();
        when(profileRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundByIdException.class,
                () -> profileService.updateProfile(id, Profile.builder().build()));
    }

    // ---------------- GET BY USER ID ----------------

    @Test
    void getProfileByUserId_success() {
        UUID userId = UUID.randomUUID();
        Profile profile = Profile.builder().userId(userId).build();

        when(profileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));

        Profile result = profileService.getProfileByUserId(userId);

        assertNotNull(result);
        assertEquals(userId, result.getUserId());
    }

    @Test
    void getProfileByUserId_notFound() {
        UUID userId = UUID.randomUUID();
        when(profileRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundByIdException.class, () -> profileService.getProfileByUserId(userId));
    }

    // ---------------- STATS & FILTERING ----------------

    @Test
    void getProfilesByGender_success() {
        Profile male = Profile.builder().gender(Genders.MALE).build();
        Profile female = Profile.builder().gender(Genders.FEMALE).build();

        when(profileRepository.findAll()).thenReturn(List.of(male, female));
        when(profileMapper.toDto(any(Profile.class))).thenReturn(new ProfileDTO());

        List<ProfileDTO> result = profileService.getProfilesByGender(Genders.MALE);

        assertEquals(1, result.size());
        verify(profileMapper, times(1)).toDto(male);
        verify(profileMapper, never()).toDto(female);
    }

    @Test
    void searchProfiles_shouldFindByNameSurnameAndBio() {
        Profile p1 = Profile.builder().name("John").surname("Doe").build();
        Profile p2 = Profile.builder().name("Jane").surname("Smith").bioDescription("I love Java").build();
        Profile p3 = Profile.builder().name("Bob").surname("Marley").build();

        when(profileRepository.findAll()).thenReturn(List.of(p1, p2, p3));
        when(profileMapper.toDto(any(Profile.class))).thenReturn(new ProfileDTO());
        List<ProfileDTO> resultBySurname = profileService.searchProfiles("smi");
        assertEquals(1, resultBySurname.size());

        List<ProfileDTO> resultByBio = profileService.searchProfiles("JAVA");
        assertEquals(1, resultByBio.size());

        List<ProfileDTO> resultByName = profileService.searchProfiles("John");
        assertEquals(1, resultByName.size());
    }

    @Test
    void countProfiles_success() {
        when(profileRepository.count()).thenReturn(10L);

        long result = profileService.countProfiles();

        assertEquals(10L, result);
        verify(profileRepository).count();
    }
}

