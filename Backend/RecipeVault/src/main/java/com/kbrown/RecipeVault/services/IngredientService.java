package com.kbrown.RecipeVault.services;

import java.util.List;
import java.util.UUID;

import com.kbrown.RecipeVault.domain.CreateIngredientRequest;
import com.kbrown.RecipeVault.domain.entities.Ingredient;

public interface IngredientService {
    Ingredient createIngredient(CreateIngredientRequest request);

    List<Ingredient> listIngredients();

    void deleteIngredient(UUID ingredientId);
}
