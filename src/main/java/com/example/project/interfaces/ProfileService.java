package com.example.project.interfaces;

import com.example.project.dto.ProfileDTO;
import com.example.project.entity.Profile;
import com.example.project.enums.Genders;

import java.util.List;
import java.util.UUID;

public interface ProfileService {
    List<ProfileDTO> getAllProfiles();

    Profile getProfileById(UUID id);

    Profile getProfileByUserId(String userId);

    List<ProfileDTO> getProfilesByGender(Genders gender);

    List<ProfileDTO> searchProfiles(String query);

    long countProfiles();

    Profile createProfile(ProfileDTO profile);

    Profile updateProfile(UUID id, Profile profile);

    void deleteProfile(UUID id);
}
