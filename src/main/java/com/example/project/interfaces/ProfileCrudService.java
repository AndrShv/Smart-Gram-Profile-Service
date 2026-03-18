package com.example.project.interfaces;


import com.example.project.dto.ProfileDTO;
import com.example.project.entity.Profile;

import java.util.UUID;

public interface ProfileCrudService {
    Profile createProfile(ProfileDTO profile) throws Exception;
    Profile updateProfile(UUID id, Profile profile) throws Exception;
    void deleteProfile(UUID id);
    Profile getProfileById(UUID id) throws Exception;
    Profile getProfileByUserId(UUID userId);
}

