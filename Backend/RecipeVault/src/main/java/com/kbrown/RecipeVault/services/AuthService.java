package com.kbrown.RecipeVault.services;

import org.springframework.security.core.userdetails.UserDetails;

import com.kbrown.RecipeVault.domain.UserLoginRequest;

public interface AuthService {
    UserDetails authenticate(String email, String password);
    String generateToken(UserDetails userDetails);
    // String login(UserLoginRequest userLoginRequest);
    UserDetails validateToken(String token);
}
