package com.kbrown.RecipeVault.services.impl;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.kbrown.RecipeVault.domain.CreateUserRequest;
import com.kbrown.RecipeVault.domain.UpdatePasswordRequest;
import com.kbrown.RecipeVault.domain.UpdateUserRequest;
import com.kbrown.RecipeVault.domain.UserLoginRequest;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.AuthException;
import com.kbrown.RecipeVault.exceptions.UpdatePasswordException;
import com.kbrown.RecipeVault.exceptions.UpdateUserException;
import com.kbrown.RecipeVault.exceptions.UserException;
import com.kbrown.RecipeVault.exceptions.UserNotFoundException;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.UserService;
import com.kbrown.RecipeVault.util.JwtUtil;

@Service 
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Autowired 
    private PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User createUser(CreateUserRequest request) {
        if (!request.getPassword().equals(request.getPasswordConfirm())) {
            throw new UserException("Passwords do not match"); // Maybe create a custom user exception in the future
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            System.out.println(userRepository.findByEmail(request.getEmail()).get());
            throw new UserException("Email already registered");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        
        String password = passwordEncoder.encode(request.getPassword());
        user.setPassword(password);

        return userRepository.save(user);
    }

    @Override
    public void deleteUserById(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(String.format("User not found with ID: %s", id)));

        userRepository.delete(user);
    }

    @Override
    public User findByEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(String.format("User not found with email: %s", email)));

        return user;
    }

    @Override
    public Page<User> listAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    public User getUserById(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(String.format("User not found with ID: %s", id)));

        return user;
    }

    @Override 
    public User updatePassword(UpdatePasswordRequest request, UUID id) {
        if (request.getId() == null) {
            throw new UpdatePasswordException("Request ID cannot be null");
        }

        if (!request.getId().equals(id)) {
            throw new UpdatePasswordException("Request ID and user ID must match");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new UpdatePasswordException("Passwords do not match");
        }

        User user = userRepository.findById(id).orElseThrow(() -> new Error("User not found with ID: " + id.toString()));

        String password = passwordEncoder.encode(request.getPassword());
        user.setPassword(password);
        
        return userRepository.save(user);
    }

    // Takes in a request with updated user info and the id of the user to be updated
    @Override
    public User updateUser(UpdateUserRequest request, UUID userId) {
        if (request.getId() == null) {
            throw new UpdateUserException("Request ID cannot be null");
        }

        if (!request.getId().equals(userId)) {
            throw new UpdateUserException("Request ID and user ID must match");
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new Error("User not found with ID: " + userId.toString()));

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        return userRepository.save(user);
    } 
}
