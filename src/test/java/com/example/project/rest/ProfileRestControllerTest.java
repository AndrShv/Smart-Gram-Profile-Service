package com.example.project.rest;


import com.example.project.dto.ProfileDTO;
import com.example.project.entity.Profile;
import com.example.project.enums.Genders;
import com.example.project.mappers.ProfileMapper;
import com.example.project.service.ProfileServiceImpl;
import com.example.project.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileRestController.class)

class ProfileRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProfileServiceImpl profileService;

    @MockBean
    private ProfileMapper profileMapper;

    // ---------- GET /api/profiles/all ----------
    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllProfiles_success() throws Exception {
        ProfileDTO dto = ProfileDTO.builder()
                .name("John")
                .surname("Doe")
                .gender(Genders.MALE)
                .build();

        Mockito.when(profileService.getAllProfiles())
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

        Mockito.when(profileService.getProfileById(id)).thenReturn(profile);
        Mockito.when(profileMapper.toDto(profile)).thenReturn(dto);

        mockMvc.perform(get("/api/profiles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"));
    }

    // ---------- POST /api/profiles ----------
    @Test
    @WithMockUser
    void createProfile_success() throws Exception {
        ProfileDTO dto = ProfileDTO.builder()
                .name("John")
                .surname("Doe")
                .gender(Genders.MALE)
                .build();

        Profile profile = Profile.builder()
                .id(UUID.randomUUID())
                .name("John")
                .surname("Doe")
                .gender(Genders.MALE)
                .build();

        Mockito.when(profileService.createProfile(any(ProfileDTO.class)))
                .thenReturn(profile);
        Mockito.when(profileMapper.toDto(profile))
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

        Mockito.verify(profileService).deleteProfile(id);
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

        Mockito.when(profileService.getProfilesByGender(Genders.FEMALE))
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

        Mockito.when(profileService.searchProfiles("john"))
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
        Mockito.when(profileService.countProfiles()).thenReturn(10L);

        mockMvc.perform(get("/api/profiles/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("10"));
    }
}
