package com.kbrown.RecipeVault.services;

import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// TODO - Separate recipeIngredient creation and recipe addition into different functions
public interface RecipeIngredientService {
    // RecipeIngredient createIngredient();

    // RecipeIngredient addIngredientToRecipe(UUID recipeId, UUID userId, CreateRecipeIngredientRequest request);

    List<RecipeIngredient> getIngredients(UUID recipeId);

    // void removeIngredientFromRecipe(UUID recipeId, UUID ingredientId);
}
