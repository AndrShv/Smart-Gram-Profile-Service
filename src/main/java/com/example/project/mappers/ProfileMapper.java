package com.example.project.mappers;


import com.example.project.dto.ProfileDTO;
import com.example.project.entity.Profile;
import com.example.project.enums.Countries;
import org.mapstruct.*;

import java.time.LocalDate;
import java.util.UUID;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProfileMapper {

    /* =======================
       ENTITY → DTO
       ======================= */
    @Mapping(target = "id", source = "id", qualifiedByName = "uuidToString")
    @Mapping(target = "userId", source = "userId", qualifiedByName = "uuidToString")
    @Mapping(target = "location", source = "location", qualifiedByName = "countryToString")
    @Mapping(target = "birthDate", source = "birthDate", qualifiedByName = "dateToString")
    @Mapping(target = "followersIds", source = "followersId")
    @Mapping(target = "followingIds", source = "followingsId")
    @Mapping(target = "postsIds", source = "postsId")
    ProfileDTO toDto(Profile profile);

    /* =======================
       DTO → ENTITY
       ======================= */
    @Mapping(target = "id", source = "id", qualifiedByName = "stringToUuid")
    @Mapping(target = "userId", source = "userId", qualifiedByName = "stringToUuid")
    @Mapping(target = "location", source = "location", qualifiedByName = "stringToCountry")
    @Mapping(target = "birthDate", source = "birthDate", qualifiedByName = "stringToDate")
    @Mapping(target = "followersId", source = "followersIds")
    @Mapping(target = "followingsId", source = "followingIds")
    @Mapping(target = "postsId", source = "postsIds")
    Profile toEntity(ProfileDTO dto);

    /* =======================
       UPDATE EXISTING ENTITY
       ======================= */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "location", source = "location", qualifiedByName = "stringToCountry")
    @Mapping(target = "birthDate", source = "birthDate", qualifiedByName = "stringToDate")
    void updateEntity(ProfileDTO dto, @MappingTarget Profile entity);

    /* =======================
       CUSTOM CONVERTERS
       ======================= */

    @Named("uuidToString")
    static String uuidToString(UUID uuid) {
        return uuid != null ? uuid.toString() : null;
    }

    @Named("stringToUuid")
    static UUID stringToUuid(String value) {
        return value != null ? UUID.fromString(value) : null;
    }

    @Named("dateToString")
    static String dateToString(LocalDate date) {
        return date != null ? date.toString() : null;
    }

    @Named("stringToDate")
    static LocalDate stringToDate(String value) {
        return value != null ? LocalDate.parse(value) : null;
    }

    @Named("countryToString")
    static String countryToString(Countries country) {
        return country != null ? country.name() : null;
    }

    @Named("stringToCountry")
    static Countries stringToCountry(String value) {
        return value != null ? Countries.valueOf(value) : null;
    }
}

