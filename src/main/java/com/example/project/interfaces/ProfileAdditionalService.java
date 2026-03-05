package com.example.project.interfaces;


import com.example.project.dto.ProfileDTO;
import com.example.project.enums.Genders;

import java.util.List;

public interface ProfileAdditionalService {
    List<ProfileDTO> getAllProfiles();
    List<ProfileDTO> getProfilesByGender(Genders gender);
    List<ProfileDTO> searchProfiles(String query);

}
