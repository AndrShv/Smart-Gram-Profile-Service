package com.example.project.rest;


import com.example.project.dto.ProfileDTO;
import com.example.project.entity.Profile;
import com.example.project.service.ProfileServiceImpl;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@AllArgsConstructor
public class ProfileRestController {
    private final ProfileServiceImpl profileService;



    @GetMapping("/all")
    public List<ProfileDTO> getAllProfiles() {
        return profileService.getAllProfiles();
    }


    @GetMapping("/{id} ")
    public Profile getProfileById(UUID id) {
        return profileService.getProfileById(id);
    }


}
