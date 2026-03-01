package com.example.project.rest;

import com.example.project.dto.NotificationDTO;
import com.example.project.entity.Notification;
import com.example.project.filters.JwtFilter;
import com.example.project.interfaces.NotificationCrudService;
import com.example.project.mappers.NotificationMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@WebMvcTest(
        controllers = NotificationRestController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtFilter.class
        )
)@WithMockUser(username = "john", roles = "ADMIN")
class NotificationRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NotificationCrudService notificationService;

    @MockBean
    private NotificationMapper notificationMapper;



    @TestConfiguration
    @EnableMethodSecurity
    static class TestSecurityConfig {
        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            http
                    .csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }
    }

    // =========================
    // GET /api/notifications/my
    // =========================

    @Test
    void myNotifications_success() throws Exception {
        UUID id = UUID.randomUUID();

        Notification entity = new Notification();
        NotificationDTO dto = new NotificationDTO();
        dto.setId(id);

        when(notificationService.getCurrentUserNotifications())
                .thenReturn(List.of(entity));

        when(notificationMapper.toDto(entity))
                .thenReturn(dto);

        mockMvc.perform(get("/api/notifications/my"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()));
    }

    @Test
    void myNotifications_emptyList() throws Exception {
        when(notificationService.getCurrentUserNotifications())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/notifications/my"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void myNotifications_serviceThrows() throws Exception {
        when(notificationService.getCurrentUserNotifications())
                .thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/api/notifications/my"))
                .andExpect(status().isInternalServerError());
    }

    // =========================
    // GET /api/notifications/{id}
    // =========================

    @Test
    void getById_success() throws Exception {
        UUID id = UUID.randomUUID();

        Notification entity = new Notification();
        NotificationDTO dto = new NotificationDTO();
        dto.setId(id);

        when(notificationService.getNotificationById(id)).thenReturn(entity);
        when(notificationMapper.toDto(entity)).thenReturn(dto);

        mockMvc.perform(get("/api/notifications/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void getById_notFound() throws Exception {
        UUID id = UUID.randomUUID();

        when(notificationService.getNotificationById(id))
                .thenThrow(new RuntimeException("Not found"));

        mockMvc.perform(get("/api/notifications/" + id))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void getById_invalidUUID() throws Exception {
        mockMvc.perform(get("/api/notifications/not-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getById_mapperCalled() throws Exception {
        UUID id = UUID.randomUUID();

        Notification entity = new Notification();
        NotificationDTO dto = new NotificationDTO();

        when(notificationService.getNotificationById(id)).thenReturn(entity);
        when(notificationMapper.toDto(entity)).thenReturn(dto);

        mockMvc.perform(get("/api/notifications/" + id))
                .andExpect(status().isOk());

        verify(notificationMapper).toDto(entity);
    }

    // =========================
    // DELETE /api/notifications/{id}
    // =========================

    @Test
    void delete_success() throws Exception {
        UUID id = UUID.randomUUID();

        doNothing().when(notificationService).deleteNotificationById(id);

        mockMvc.perform(delete("/api/notifications/" + id))
                .andExpect(status().isNoContent());

        verify(notificationService).deleteNotificationById(id);
    }

    @Test
    void delete_notFound() throws Exception {
        UUID id = UUID.randomUUID();

        doThrow(new RuntimeException("Not found"))
                .when(notificationService)
                .deleteNotificationById(id);

        mockMvc.perform(delete("/api/notifications/" + id))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void delete_invalidUUID() throws Exception {
        mockMvc.perform(delete("/api/notifications/invalid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void delete_calledOnce() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/notifications/" + id))
                .andExpect(status().isNoContent());

        verify(notificationService, times(1))
                .deleteNotificationById(id);
    }
}
