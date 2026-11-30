package com.kbrown.RecipeVault.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kbrown.RecipeVault.domain.CreateUserRequest;
import com.kbrown.RecipeVault.domain.UpdatePasswordRequest;
import com.kbrown.RecipeVault.domain.UpdateUserRequest;
import com.kbrown.RecipeVault.domain.dtos.userDtos.CreateUserRequestDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.CreateUserResponseDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.GetUserByIdResponseDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.ListAllUsersResponseDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.UpdatePasswordRequestDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.UpdateUserRequestDto;
import com.kbrown.RecipeVault.domain.dtos.userDtos.UpdateUserResponseDto;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.mappers.UserMapper;
import com.kbrown.RecipeVault.services.UserService;

import jakarta.validation.Valid;

// TODO - Update cross origin closer to finishline
// TODO - Look into @ControllerAdvice with GlobalExceptionHandling - Intercepts thrown errors from the service layer
@CrossOrigin 
@RestController 
@RequestMapping(path = "/api/v1/users")
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userservice, UserMapper userMapper) {
        this.userService = userservice;
        this.userMapper = userMapper;
    }

    @GetMapping("/allUsers") 
    public ResponseEntity<Page<ListAllUsersResponseDto>> listAllUsers(Pageable pageable) {
        Page<User> users = userService.listAllUsers(pageable);

        return ResponseEntity.ok(users.map(userMapper::toListAllUsersResponseDto));
    }

    // TODO: Maybe edit this one out? Or change it for security reasons
    // @GetMapping("/{id}")
    // public ResponseEntity<GetUserByIdResponseDto> getUserById(@PathVariable UUID id) {
    //     User user = userService.getUserById(id);

    //     return ResponseEntity.ok(userMapper.toGetUserByIdResponseDto(user));
    // }

    @PostMapping("/createUser") 
    public ResponseEntity<CreateUserResponseDto> createUser(@Valid @RequestBody CreateUserRequestDto createUserRequestDto) {
        CreateUserRequest createUserRequest = userMapper.fromCreateUserRequestDto(createUserRequestDto);

        User user = userService.createUser(createUserRequest);

        CreateUserResponseDto createUserResponseDto = userMapper.toCreateUserResponseDto(user);

        return new ResponseEntity<>(createUserResponseDto, HttpStatus.CREATED);
    }

    @PutMapping("/updateUser")
    public ResponseEntity<UpdateUserResponseDto> updateUserById(@RequestAttribute UUID userId, 
        @Valid @RequestBody UpdateUserRequestDto updateUserRequestDto) {

        UpdateUserRequest updateUserRequest = userMapper.fromUpdateUserRequestDto(updateUserRequestDto);
        User user = userService.updateUser(updateUserRequest, userId);

        UpdateUserResponseDto updateUserResponseDto = userMapper.toUpdateUserResponseDto(user);

        return new ResponseEntity<>(updateUserResponseDto, HttpStatus.OK);
    }

    @PutMapping("/updatePassword")
    public ResponseEntity<Void> updateUserPasswordById(@RequestAttribute UUID userId, 
        @Valid @RequestBody UpdatePasswordRequestDto updatePasswordRequestDto) {
        
        UpdatePasswordRequest updatePasswordRequest = userMapper.fromUpdatePasswordRequestDto(updatePasswordRequestDto);
        userService.updatePassword(updatePasswordRequest, userId);

        // No body to send back, so 204 No Content (the frontend skips parsing on 204)
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteUserById(@RequestAttribute UUID userId) {
        userService.deleteUserById(userId);

        return ResponseEntity.noContent().build();
    }
}
