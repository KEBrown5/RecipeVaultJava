package com.kbrown.RecipeVault.util;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.repositories.IngredientRepository;

// Populates database ingredients with examples for testing
// Command Line Runner runs at startup
@Component 
public class Populater implements CommandLineRunner {
    private final IngredientRepository ingredientRepository;

    public Populater(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @Override
    public void run(String... args) {
        if (ingredientRepository.count() > 0) return; // don't re-seed on every restart

        ingredientRepository.saveAll(List.of(
            new Ingredient(null, "Flour", "notes", null),
            new Ingredient(null, "Chocolate Chips", "notes", null),
            new Ingredient(null, "Butter", "notes", null)
        ));
    }
}
