package com.example.project.mappers;

import com.example.project.dto.SubscriptionDTO;
import com.example.project.entity.Subscriptions;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubscriptionsMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "ownerUserId", source = "ownerUserId")
    @Mapping(target = "followingUserId", source = "followingUserId")
    @Mapping(target = "createdAt", source = "createdAt")
    SubscriptionDTO toDto(Subscriptions subscriptions);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "ownerUserId", source = "ownerUserId")
    @Mapping(target = "followingUserId", source = "followingUserId")
    @Mapping(target = "createdAt", source = "createdAt")
    Subscriptions toEntity(SubscriptionDTO dto);
}
