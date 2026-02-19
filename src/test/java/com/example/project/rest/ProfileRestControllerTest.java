package com.example.project.rest;


import com.example.project.configs.SecurityConfig;
import com.example.project.dto.ProfileDTO;
import com.example.project.entity.Profile;
import com.example.project.enums.Countries;
import com.example.project.enums.Genders;
import com.example.project.enums.RelationsStatus;
import com.example.project.exceptions.UserNotFoundByIdException;
import com.example.project.mappers.ProfileMapper;
import com.example.project.service.MinioService;
import com.example.project.service.ProfileServiceImpl;
import com.example.project.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileRestController.class)
@WithMockUser(username = "john", roles = "ADMIN")
class ProfileRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;


    @MockBean
    private MinioService minioService;

    @MockBean
    private ProfileServiceImpl profileService;

    @MockBean
    private ProfileMapper profileMapper;


    @TestConfiguration
    @EnableMethodSecurity
    static class TestSecurityConfig {
        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            http
                    .csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(auth -> auth
                            .anyRequest().permitAll()
                    );
            return http.build();
        }
    }

    // ---------- GET /api/profiles/all ----------
    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllProfiles_success() throws Exception {
        ProfileDTO dto = ProfileDTO.builder()
                .name("John")
                .surname("Doe")
                .gender(Genders.MALE)
                .build();

        when(profileService.getAllProfiles())
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/profiles/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John"));
    }

    // ---------- GET /api/profiles/{id} ----------
    @Test
    @WithMockUser
    void getProfileById_success() throws Exception {
        UUID id = UUID.randomUUID();

        Profile profile = Profile.builder()
                .id(id)
                .name("John")
                .surname("Doe")
                .gender(Genders.MALE)
                .build();

        ProfileDTO dto = ProfileDTO.builder()
                .name("John")
                .surname("Doe")
                .gender(Genders.MALE)
                .build();

        when(profileService.getProfileById(id)).thenReturn(profile);
        when(profileMapper.toDto(profile)).thenReturn(dto);

        mockMvc.perform(get("/api/profiles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"));
    }

    // ---------- POST /api/profiles ----------
    @Test
    @WithMockUser
    void createProfile_success() throws Exception {
        // 1. Добавляем недостающие поля в DTO
        ProfileDTO dto = ProfileDTO.builder()
                .name("John")
                .surname("Doe")
                .gender(Genders.MALE)
                .relationStatus(RelationsStatus.SINGLE)
                .bioDescription("Some bio description")
                .location(String.valueOf(Countries.BELGIUM))
                .build();

        Profile profile = Profile.builder()
                .id(UUID.randomUUID())
                .name("John")
                .surname("Doe")
                .gender(Genders.MALE)
                .build();

        when(profileService.createProfile(any(ProfileDTO.class)))
                .thenReturn(profile);
        when(profileMapper.toDto(profile))
                .thenReturn(dto);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("John"));
    }

    // ---------- DELETE /api/profiles/{id} ----------
    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteProfile_success() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/profiles/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(profileService).deleteProfile(id);
    }


    // ---------- GET /api/profiles/gender/{gender} ----------
    @Test
    @WithMockUser(roles = "ADMIN")
    void getProfilesByGender_success() throws Exception {
        ProfileDTO dto = ProfileDTO.builder()
                .name("Anna")
                .surname("Smith")
                .gender(Genders.FEMALE)
                .build();

        when(profileService.getProfilesByGender(Genders.FEMALE))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/profiles/gender/FEMALE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gender").value("FEMALE"));
    }

    // ---------- GET /api/profiles/search ----------
    @Test
    @WithMockUser
    void searchProfiles_success() throws Exception {
        ProfileDTO dto = ProfileDTO.builder()
                .name("John")
                .surname("Doe")
                .build();

        when(profileService.searchProfiles("john"))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/profiles/search")
                        .param("query", "john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John"));
    }

    // ---------- GET /api/profiles/count ----------
    @Test
    @WithMockUser(roles = "ADMIN")
    void countProfiles_success() throws Exception {
        when(profileService.countProfiles()).thenReturn(10L);

        mockMvc.perform(get("/api/profiles/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("10"));
    }


    @Test
    void uploadAvatar_success() throws Exception {
        UUID profileId = UUID.randomUUID();
        String userId = "76d87ded-3e92-490b-a750-8d07e3b6be6d";
        String avatarUrl = "http://minio/avatar.png";

        Profile profile = new Profile();
        profile.setId(profileId);
        profile.setUserId(UUID.fromString(userId));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "avatar.png",
                "image/png",
                "test image content".getBytes()
        );

        when(profileService.getProfileById(profileId)).thenReturn(profile);
        when(minioService.uploadAvatar(file, UUID.fromString(userId))).thenReturn(avatarUrl);

        mockMvc.perform(multipart("/api/profiles/{id}/avatar", profileId)
                                .file(file)
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarUrl").value(avatarUrl));

        verify(profileService).getProfileById(profileId);
        verify(minioService).uploadAvatar(file, UUID.fromString(userId));
        verify(profileService).updateProfile(profileId, profile);
    }

    @Test
    void uploadAvatar_withoutFile_shouldReturn400() throws Exception {
        UUID profileId = UUID.randomUUID();

        mockMvc.perform(multipart("/api/profiles/{id}/avatar", profileId)
                                .with(csrf()))
                .andExpect(status().isBadRequest());
    }


    @Test
    @WithMockUser
    void getProfileById_notFound() throws Exception {
        UUID id = UUID.randomUUID();

        when(profileService.getProfileById(id))
                .thenThrow(new UserNotFoundByIdException("Profile not found"));

        mockMvc.perform(get("/api/profiles/{id}", id))
                .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "USER")
    void deleteProfile_forbidden() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/profiles/{id}", id)
                        .with(csrf()))
                .andExpect(status().isForbidden());

        Mockito.verify(profileService, Mockito.never())
                .deleteProfile(any());
    }


    @Test
    @WithMockUser
    void createProfile_validationError() throws Exception {
        ProfileDTO dto = ProfileDTO.builder()
                .name("") // invalid
                .surname("")
                .build();

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }



    @Test
    @WithMockUser(roles = "ADMIN")
    void getProfilesByGender_emptyList() throws Exception {
        when(profileService.getProfilesByGender(Genders.MALE))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/profiles/gender/MALE"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }


    @Test
    @WithMockUser
    void searchProfiles_emptyResult() throws Exception {
        when(profileService.searchProfiles("unknown"))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/profiles/search")
                        .param("query", "unknown"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }



    @Test
    @WithMockUser(roles = "ADMIN")
    void countProfiles_zero() throws Exception {
        when(profileService.countProfiles()).thenReturn(0L);

        mockMvc.perform(get("/api/profiles/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("0"));
    }



    @Test
    @WithMockUser
    void uploadAvatar_profileNotFound() throws Exception {
        UUID profileId = UUID.randomUUID();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "avatar.png",
                "image/png",
                "img".getBytes()
        );

        when(profileService.getProfileById(profileId))
                .thenThrow(new UserNotFoundByIdException("Profile not found"));

        mockMvc.perform(multipart("/api/profiles/{id}/avatar", profileId)
                        .file(file)
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }



    @Test
    @WithMockUser
    void uploadAvatar_emptyFile_shouldReturn400() throws Exception {
        UUID profileId = UUID.randomUUID();

        Profile profile = new Profile();
        profile.setId(profileId);
        when(profileService.getProfileById(profileId)).thenReturn(profile);

        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "",
                "image/png",
                new byte[0]
        );

        mockMvc.perform(multipart("/api/profiles/{id}/avatar", profileId)
                        .file(emptyFile)
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }


    @Test
    @WithMockUser
    void getAvatar_png_success() throws Exception {
        UUID id = UUID.randomUUID();

        Profile profile = new Profile();
        profile.setId(id);
        profile.setAvatarUrl("http://minio/bucket/avatar.png");

        byte[] image = "png-image".getBytes();

        when(profileService.getProfileById(id)).thenReturn(profile);
        when(minioService.getAvatar(profile.getAvatarUrl())).thenReturn(image);

        mockMvc.perform(get("/api/profiles/{id}/avatar", id))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/png"))
                .andExpect(content().bytes(image));
    }


    @Test
    @WithMockUser
    void getAvatar_jpg_success() throws Exception {
        UUID id = UUID.randomUUID();

        Profile profile = new Profile();
        profile.setId(id);
        profile.setAvatarUrl("http://minio/bucket/avatar.jpg");

        byte[] image = "jpg-image".getBytes();

        when(profileService.getProfileById(id)).thenReturn(profile);
        when(minioService.getAvatar(profile.getAvatarUrl())).thenReturn(image);

        mockMvc.perform(get("/api/profiles/{id}/avatar", id))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/jpeg"))
                .andExpect(content().bytes(image));
    }


    @Test
    @WithMockUser
    void getAvatar_nullUrl_shouldReturn404() throws Exception {
        UUID id = UUID.randomUUID();

        Profile profile = new Profile();
        profile.setId(id);
        profile.setAvatarUrl(null);

        when(profileService.getProfileById(id)).thenReturn(profile);

        mockMvc.perform(get("/api/profiles/{id}/avatar", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void getAvatar_blankUrl_shouldReturn404() throws Exception {
        UUID id = UUID.randomUUID();

        Profile profile = new Profile();
        profile.setId(id);
        profile.setAvatarUrl("   ");

        when(profileService.getProfileById(id)).thenReturn(profile);

        mockMvc.perform(get("/api/profiles/{id}/avatar", id))
                .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser
    void getAvatar_minioThrows_shouldReturn404() throws Exception {
        UUID id = UUID.randomUUID();

        Profile profile = new Profile();
        profile.setId(id);
        profile.setAvatarUrl("http://minio/bucket/avatar.png");

        when(profileService.getProfileById(id)).thenReturn(profile);
        when(minioService.getAvatar(any())).thenThrow(new RuntimeException("Minio error"));

        mockMvc.perform(get("/api/profiles/{id}/avatar", id))
                .andExpect(status().isNotFound());
    }


}
