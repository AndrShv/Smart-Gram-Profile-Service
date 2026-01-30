package com.example.project.dto;

import com.example.project.enums.Genders;
import com.example.project.enums.RelationsStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDTO {

    private String id;

    @NotNull(message = "First name cannot be null")
    private String userId;

    @NotBlank(message = "Name cannot be blank")
    private String name;

    @NotBlank(message = "Surname cannot be blank")
    private String surname;

    private String bioDescription;
    private String location;
    private String birthDate;
    private RelationsStatus relationStatus;
    private String avatarUrl;

    @NotBlank(message = "Gender cannot be blank")
    private Genders gender;

    private int followersIds;
    private int followingIds;
    private int postsIds;


}
