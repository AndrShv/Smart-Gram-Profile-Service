package com.example.project.entity;


import com.example.project.enums.Countries;
import com.example.project.enums.Genders;
import com.example.project.enums.RelationsStatus;
import com.nimbusds.openid.connect.sdk.claims.Gender;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "profiles")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Profile {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", columnDefinition = "BINARY(16)", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "userId", nullable = false)
    private UUID userId;


    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "surname", nullable = false)
    private String surname;

    @Column(name = "bio_description", length = 500)
    private String bioDescription;


    @Enumerated(EnumType.STRING)
    @Column(name = "location")
    private Countries location;

    @Column(name = "birth_date")
    private LocalDate birthDate;


    @Enumerated(EnumType.STRING)
    @Column(name = "relation_status", nullable = false)
    private RelationsStatus relationStatus;


    @Column(name = "avatar_url", length = 512)
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    private Genders gender;


    @Column(name = "post_count", nullable = false)
    private long postsCount;

    @Column(name = "followers_count", nullable = false)
    private long followersCount;

    @Column(name = "followings_count", nullable = false)
    private long followingsCount;



}


