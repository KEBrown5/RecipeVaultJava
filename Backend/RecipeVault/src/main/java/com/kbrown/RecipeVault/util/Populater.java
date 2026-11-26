package com.kbrown.RecipeVault.util;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;

// Populates database ingredients with examples for testing
// Command Line Runner runs at startup
@Component 
public class Populater implements CommandLineRunner {
    private final IngredientRepository ingredientRepository;
    private final UserRepository userRepository;

    @Autowired 
    private PasswordEncoder passwordEncoder;

    public Populater(IngredientRepository ingredientRepository, UserRepository userRepository) {
        this.ingredientRepository = ingredientRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (ingredientRepository.count() > 0) return; // don't re-seed on every restart

        ingredientRepository.saveAll(List.of(
            new Ingredient(null, "Flour", "notes", null),
            new Ingredient(null, "Chocolate Chips", "notes", null),
            new Ingredient(null, "Butter", "notes", null)
        ));

        User user = new User();
        user.setUsername("Tester");
        user.setEmail("TestEmail@gmail.com");
        user.setPassword(passwordEncoder.encode("Password"));

        userRepository.save(user);
    }
}
