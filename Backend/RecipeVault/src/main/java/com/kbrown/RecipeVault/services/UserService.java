package com.kbrown.RecipeVault.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kbrown.RecipeVault.domain.CreateUserRequest;
import com.kbrown.RecipeVault.domain.UpdatePasswordRequest;
import com.kbrown.RecipeVault.domain.UpdateUserRequest;
import com.kbrown.RecipeVault.domain.UserLoginRequest;
import com.kbrown.RecipeVault.domain.entities.User;

public interface UserService {
    Page<User> listAllUsers(Pageable pageable);

    User getUserById(UUID id);

    User findByEmail(String email);

    User createUser(CreateUserRequest request);

    User updateUser(UpdateUserRequest request, UUID id);

    void updatePassword(UpdatePasswordRequest request, UUID id);

    void deleteUserById(UUID id);

    // String login(UserLoginRequest userLoginRequest);
}
