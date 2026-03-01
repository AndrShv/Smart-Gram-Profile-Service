package com.example.project.controller;

import com.example.project.client.AuthClient;
import com.example.project.dto.ProfileDTO;
import com.example.project.dto.UserResponseDTO;
import com.example.project.enums.Countries;
import com.example.project.enums.Genders;
import com.example.project.repository.ProfileRepository;
import com.example.project.service.MinioService;
import com.example.project.service.ProfileServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Slf4j
@Controller
@RequestMapping("/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileServiceImpl profileService;
    private final MinioService minioService;
    private final ProfileRepository profileRepository;
    private final AuthClient authClient;

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        try {
            UserResponseDTO currentUser = authClient.getCurrentUser();
            UUID userId = UUID.fromString(currentUser.getId());

            if (profileRepository.existsByUserId(userId)) {
                log.info("Профиль уже существует для пользователя {}, редирект на главную", userId);
                return "redirect:http://localhost:8083/home";
            }

            model.addAttribute("profileDTO", new ProfileDTO());
            model.addAttribute("genders", Genders.values());
            model.addAttribute("countries", Countries.values());
            return "create-profile";

        } catch (Exception e) {
            log.error("Ошибка при проверке профиля", e);
            return "redirect:http://localhost:8083/home";
        }
    }

    @PostMapping("/create")
    public String createProfile(
            @ModelAttribute("profileDTO") @Valid ProfileDTO profileDTO,
            BindingResult bindingResult,
            @RequestParam("avatar") MultipartFile avatarFile,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("genders", Genders.values());
            model.addAttribute("countries", Countries.values());
            return "create-profile";
        }

        try {
            var profile = profileService.createProfile(profileDTO);

            if (!avatarFile.isEmpty()) {
                String avatarUrl = minioService.uploadAvatar(avatarFile, profile.getUserId());
                profile.setAvatarUrl(avatarUrl);
                profileService.updateProfile(profile.getId(), profile);
            }

            return "redirect:http://localhost:8083/home";

        } catch (Exception e) {
            log.error("Ошибка при создании профиля", e);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("genders", Genders.values());
            model.addAttribute("countries", Countries.values());
            return "create-profile";
        }
    }


    @GetMapping("/success")
    public String showSuccessPage() {
        return "profile-success";
    }
}

