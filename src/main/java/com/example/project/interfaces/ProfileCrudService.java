package com.example.project.interfaces;


import com.example.project.dto.ProfileDTO;
import com.example.project.entity.Profile;

import java.util.UUID;

public interface ProfileCrudService {
    Profile createProfile(ProfileDTO profile);
    Profile updateProfile(UUID id, Profile profile);
    void deleteProfile(UUID id);
    Profile getProfileById(UUID id);
    Profile getProfileByUserId(String userId);
}

