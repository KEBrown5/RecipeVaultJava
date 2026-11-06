package com.kbrown.RecipeVault.mappers;

import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.kbrown.RecipeVault.domain.CreateUserRequest;
import com.kbrown.RecipeVault.domain.UpdatePasswordRequest;
import com.kbrown.RecipeVault.domain.UpdateUserRequest;
import com.kbrown.RecipeVault.domain.dtos.userDtos.CreateUserRequestDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.CreateUserResponseDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.GetUserByIdResponseDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.ListAllUsersResponseDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.UpdatePasswordRequestDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.UpdatePasswordResponseDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.UpdateUserRequestDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.UpdateUserResponseDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.UserSummaryDto;
import com.kbrown.RecipeVault.domain.entities.User;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    ListAllUsersResponseDto toListAllUsersResponseDto(User user);

    GetUserByIdResponseDto toGetUserByIdResponseDto(User user);

    CreateUserRequest fromCreateUserRequestDto(CreateUserRequestDto createUserRequestDto);

    CreateUserResponseDto toCreateUserResponseDto(User user);

    UpdateUserRequest fromUpdateUserRequestDto(UpdateUserRequestDto updateUserRequestDto);

    UpdateUserResponseDto toUpdateUserResponseDto(User user);

    UpdatePasswordRequest fromUpdatePasswordRequestDto(UpdatePasswordRequestDto updatePasswordRequestDto);

    UpdatePasswordResponseDto toUpdatePasswordResponseDto(User user);

    UserSummaryDto ToUserSummaryDto(User user);
}
