package com.kbrown.RecipeVault.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.kbrown.RecipeVault.domain.UserLoginRequest;
import com.kbrown.RecipeVault.domain.dtos.authDtos.UserDto;
import com.kbrown.RecipeVault.domain.dtos.authDtos.UserLoginRequestDto;
import com.kbrown.RecipeVault.domain.dtos.authDtos.UserLoginResponseDto;
import com.kbrown.RecipeVault.domain.entities.User;

@Mapper (componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AuthMapper {
    UserLoginRequest fromUserLoginRequestDto(UserLoginRequestDto dto);

    UserLoginResponseDto toUserLoginResponseDto(String token);

    UserDto toGetCurrentUserResponseDto(User user);
}
