package com.kbrown.RecipeVault.services;

import java.util.List;
import java.util.UUID;

import com.kbrown.RecipeVault.domain.CreateIngredientRequest;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IngredientService {
    Ingredient createIngredient(CreateIngredientRequest request);

    Page<Ingredient> listIngredients(Pageable pageable);

    Page<Ingredient> searchIngredients(String query, Pageable pageable);

    void deleteIngredient(UUID ingredientId);

    Ingredient findOrCreate(String rawName);
}
