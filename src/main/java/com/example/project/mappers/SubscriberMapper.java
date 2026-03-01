package com.example.project.mappers;

import com.example.project.dto.SubscriberDTO;
import com.example.project.entity.Subscriber;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubscriberMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "targetUserId", source = "targetUserId")
    @Mapping(target = "subscriberUserId", source = "subscriberUserId")
    @Mapping(target = "createdAt", source = "createdAt")
    SubscriberDTO toDto(Subscriber subscriber);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "targetUserId", source = "targetUserId")
    @Mapping(target = "subscriberUserId", source = "subscriberUserId")
    @Mapping(target = "createdAt", source = "createdAt")
    Subscriber toEntity(SubscriberDTO dto);
}
