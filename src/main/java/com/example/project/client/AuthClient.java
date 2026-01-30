package com.example.project.client;




import com.example.project.configs.FeignClientInterceptor;
import com.example.project.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "auth-service", url = "${AUTH_SERVICE_URL}", configuration = FeignClientInterceptor.class)
public interface AuthClient {

    @GetMapping("/api/users")
    List<UserDTO> getAllUsers();

    @PutMapping("/api/users/{id}/role")
    void changeRole(@PathVariable UUID id,
                    @RequestParam String role);

    @DeleteMapping("/api/users/{id}")
    void deleteUser(@PathVariable UUID id);
}


