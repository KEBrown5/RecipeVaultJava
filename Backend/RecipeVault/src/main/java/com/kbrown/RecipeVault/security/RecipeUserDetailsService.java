package com.kbrown.RecipeVault.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.repositories.UserRepository;

public class RecipeUserDetailsService implements UserDetailsService {
    
    public RecipeUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private final UserRepository userRepository;

    // Finds a User entity by a given email (email is used to uniquely identify user accounts)
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new RecipeUserDetails(user);
    }
}
