package com.example.project.rest;


import com.example.project.dto.SubscriberDTO;
import com.example.project.dto.SubscriptionDTO;
import com.example.project.exceptions.AlreadySubscribedException;
import com.example.project.exceptions.NotSubscribedException;
import com.example.project.filters.JwtFilter;
import com.example.project.handlers.GlobalExceptionHandler;
import com.example.project.service.SubscriptionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = SubscriptionRestControllerTest.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtFilter.class
        )
)@WithMockUser(username = "john", roles = "ADMIN")
@Import(GlobalExceptionHandler.class)

class SubscriptionRestControllerTest {

    @Autowired
    private MockMvc mockMvc;


    @MockBean
    private SubscriptionServiceImpl subscriptionService;

    private UUID currentUserId;
    private UUID targetUserId;

    @BeforeEach
    void setUp() {
        currentUserId = UUID.fromString("00000000-0000-0000-0000-000000000123");
        targetUserId = UUID.randomUUID();
    }
    @BeforeEach
    void setupMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SubscriptionRestController(subscriptionService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }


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
    // POST /{targetUserId}/subscribe
    // =========================
    @Test
    @WithMockUser(username = "00000000-0000-0000-0000-000000000123", roles = "ADMIN")
    void subscribe_success() throws Exception {
        UUID currentUserId = UUID.fromString("00000000-0000-0000-0000-000000000123");

        doNothing().when(subscriptionService).subscribe(currentUserId, targetUserId);

        mockMvc.perform(post("/api/subscriptions/" + targetUserId + "/subscribe"))
                .andExpect(status().isOk());

        verify(subscriptionService).subscribe(currentUserId, targetUserId);
    }
    @Test
    @WithMockUser(username = "00000000-0000-0000-0000-000000000123", roles = "ADMIN")
    void subscribe_alreadySubscribed() throws Exception {
        doThrow(new AlreadySubscribedException("Вы уже подписаны на этого пользователя"))
                .when(subscriptionService).subscribe(currentUserId, targetUserId);

        mockMvc.perform(post("/api/subscriptions/" + targetUserId + "/subscribe"))
                .andExpect(status().isConflict());
    }

    @Test
    void subscribe_invalidUUID() throws Exception {
        mockMvc.perform(post("/api/subscriptions/invalid-uuid/subscribe"))
                .andExpect(status().isBadRequest());
    }

    // =========================
    // DELETE /{targetUserId}/unsubscribe
    // =========================
    @Test
    @WithMockUser(username = "00000000-0000-0000-0000-000000000123", roles = "ADMIN")
    void unsubscribe_success() throws Exception {
        doNothing().when(subscriptionService).unsubscribe(currentUserId, targetUserId);

        mockMvc.perform(delete("/api/subscriptions/" + targetUserId + "/unsubscribe"))
                .andExpect(status().isOk());

        verify(subscriptionService).unsubscribe(currentUserId, targetUserId);
    }

    @Test
    @WithMockUser(username = "00000000-0000-0000-0000-000000000123", roles = "ADMIN")
    void unsubscribe_notSubscribed() throws Exception {
        doThrow(new NotSubscribedException("Вы не подписаны на этого пользователя"))
                .when(subscriptionService).unsubscribe(currentUserId, targetUserId);

        mockMvc.perform(delete("/api/subscriptions/" + targetUserId + "/unsubscribe"))
                .andExpect(status().isBadRequest());
    }

    // =========================
    // GET /{userId}/followers
    // =========================
    @Test
    void getFollowers_success() throws Exception {
        SubscriberDTO s = SubscriberDTO.builder()
                .id(UUID.randomUUID())
                .targetUserId(targetUserId)
                .subscriberUserId(currentUserId)
                .createdAt(LocalDateTime.now())
                .build();

        when(subscriptionService.getFollowers(targetUserId))
                .thenReturn(List.of(s));

        mockMvc.perform(get("/api/subscriptions/" + targetUserId + "/followers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(s.getId().toString()));
    }

    @Test
    void getFollowers_emptyList() throws Exception {
        when(subscriptionService.getFollowers(targetUserId)).thenReturn(List.of());

        mockMvc.perform(get("/api/subscriptions/" + targetUserId + "/followers"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    // =========================
    // GET /{userId}/followings
    // =========================
    @Test
    void getFollowings_success() throws Exception {
        SubscriptionDTO s = SubscriptionDTO.builder()
                .id(UUID.randomUUID())
                .ownerUserId(currentUserId)
                .followingUserId(targetUserId)
                .createdAt(LocalDateTime.now())
                .build();

        when(subscriptionService.getFollowings(currentUserId)).thenReturn(List.of(s));

        mockMvc.perform(get("/api/subscriptions/" + currentUserId + "/followings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(s.getId().toString()));
    }

    @Test
    void getFollowings_emptyList() throws Exception {
        when(subscriptionService.getFollowings(currentUserId)).thenReturn(List.of());

        mockMvc.perform(get("/api/subscriptions/" + currentUserId + "/followings"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    // =========================
    // GET /{targetUserId}/is-subscribed
    // =========================
    @Test
    @WithMockUser(username = "00000000-0000-0000-0000-000000000123", roles = "ADMIN")
    void isSubscribed_true() throws Exception {
        when(subscriptionService.isSubscribed(currentUserId, targetUserId)).thenReturn(true);

        mockMvc.perform(get("/api/subscriptions/" + targetUserId + "/is-subscribed"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @WithMockUser(username = "00000000-0000-0000-0000-000000000123", roles = "ADMIN")
    void isSubscribed_false() throws Exception {
        when(subscriptionService.isSubscribed(currentUserId, targetUserId)).thenReturn(false);

        mockMvc.perform(get("/api/subscriptions/" + targetUserId + "/is-subscribed"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    // =========================
    // GET /{userId}/followers/count
    // =========================
    @Test
    void getFollowersCount_success() throws Exception {
        when(subscriptionService.getFollowersCount(targetUserId)).thenReturn(5L);

        mockMvc.perform(get("/api/subscriptions/" + targetUserId + "/followers/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));
    }

    // =========================
    // GET /{userId}/followings/count
    // =========================
    @Test
    void getFollowingsCount_success() throws Exception {
        when(subscriptionService.getFollowingsCount(currentUserId)).thenReturn(3L);

        mockMvc.perform(get("/api/subscriptions/" + currentUserId + "/followings/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("3"));
    }
}
