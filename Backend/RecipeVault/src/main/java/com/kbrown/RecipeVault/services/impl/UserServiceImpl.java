package com.kbrown.RecipeVault.services.impl;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.kbrown.RecipeVault.domain.CreateUserRequest;
import com.kbrown.RecipeVault.domain.UpdatePasswordRequest;
import com.kbrown.RecipeVault.domain.UpdateUserRequest;
import com.kbrown.RecipeVault.domain.UserLoginRequest;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.AuthException;
import com.kbrown.RecipeVault.exceptions.UpdatePasswordException;
import com.kbrown.RecipeVault.exceptions.UserException;
import com.kbrown.RecipeVault.exceptions.UserNotFoundException;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.ImageStorageService;
import com.kbrown.RecipeVault.services.RecipeService;
import com.kbrown.RecipeVault.services.UserService;
import com.kbrown.RecipeVault.util.JwtUtil;

import org.springframework.transaction.annotation.Transactional;

@Service 
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final ImageStorageService imageStorageService;

    @Autowired 
    private PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, ImageStorageService imageStorageService) {
        this.userRepository = userRepository;
        this.imageStorageService = imageStorageService;
    }

    @Override
    @Transactional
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
    @Transactional 
    public void deleteUserById(UUID id) {
        // Fetch the user to delete
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(String.format("User not found with ID: %s", id)));

        // Grab image paths before the recipes are gone
        List<String> imageUrls = user.getCreatedRecipes().stream()
            .map(Recipe::getImageUrl)
            .filter(Objects::nonNull)
            .toList();

        // Delete user (Cascade removes associated relationships automatically)
        userRepository.delete(user);

        // Only remove files once the database delete has committed
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                imageUrls.forEach(imageStorageService::deleteByUrl);
            }
        });
    }

    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(String.format("User not found with email: %s", email)));

        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> listAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(String.format("User not found with ID: %s", id)));

        return user;
    }

    @Override 
    @Transactional
    public void updatePassword(UpdatePasswordRequest request, UUID id) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new UpdatePasswordException("Passwords do not match");
        }

        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(String.format("User not found with ID: %s", id)));

        String password = passwordEncoder.encode(request.getPassword());
        user.setPassword(password);
        
        userRepository.save(user);
    }

    // Takes in a request with updated user info and the id of the user to be updated (from their login token)
    @Override
    @Transactional
    public User updateUser(UpdateUserRequest request, UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(String.format("User not found with ID: %s", userId)));

        // Keeping your own email is fine; taking someone else's is not
        boolean emailTaken = userRepository.findByEmail(request.getEmail())
            .filter(existing -> !existing.getId().equals(userId))
            .isPresent();

        if (emailTaken) {
            throw new UserException("Email already registered");
        }

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        return userRepository.save(user);
    } 
}
