package com.kbrown.RecipeVault.controllers;

import jakarta.validation.Valid;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kbrown.RecipeVault.domain.UserLoginRequest;
import com.kbrown.RecipeVault.domain.dtos.authDtos.UserDto;
import com.kbrown.RecipeVault.domain.dtos.authDtos.UserLoginRequestDto;
import com.kbrown.RecipeVault.domain.dtos.authDtos.UserLoginResponseDto;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.mappers.AuthMapper;
import com.kbrown.RecipeVault.services.AuthService;
import com.kbrown.RecipeVault.services.UserService;

@RestController 
@RequestMapping (path = "/api/v1/auth")
public class AuthController {
    private final UserService userService;

    private final AuthService authService;
    private final AuthMapper authMapper;

    public AuthController(UserService userService, AuthService authService, AuthMapper authMapper) {
        this.userService = userService;
        this.authService = authService;
        this.authMapper = authMapper;
    }

    // Post endpoint for validating user login. Takes in user email and password,
    // authenticates via authService, and returns a jwt on success
    @PostMapping ("/login")
    public ResponseEntity<UserLoginResponseDto> login(@Valid @RequestBody UserLoginRequestDto userLoginRequestDto) {
        UserLoginRequest userLoginRequest = authMapper.fromUserLoginRequestDto(userLoginRequestDto);

        UserDetails userDetails = authService.authenticate(userLoginRequest.getEmail(), userLoginRequest.getPassword());

        String token = authService.generateToken(userDetails);

        UserLoginResponseDto userLoginResponseDto = authMapper.toUserLoginResponseDto(token);

        return ResponseEntity.ok(userLoginResponseDto);
    }

    // May not need
    @GetMapping ("/getCurrentUser")
    public ResponseEntity<UserDto> getCurrentUser(@RequestAttribute UUID userId) {
        User user = userService.getUserById(userId);

        UserDto getCurrentUserResponseDto = authMapper.toGetCurrentUserResponseDto(user);

        return ResponseEntity.ok(getCurrentUserResponseDto);
    }
}
