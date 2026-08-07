package com.codewithmosh.store.mapper;

import com.codewithmosh.store.dto.RegisterRequestDto;
import com.codewithmosh.store.dto.UpdateUserReq;
import com.codewithmosh.store.dto.UserDto;
import com.codewithmosh.store.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
    public interface UserMapper {
        @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
        UserDto toDto(User user);
        User toEntity(RegisterRequestDto registerRequestDto);
        void update(UpdateUserReq req, @MappingTarget User user);
    }
