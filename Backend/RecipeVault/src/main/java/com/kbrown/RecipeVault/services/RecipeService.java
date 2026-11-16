package com.kbrown.RecipeVault.services;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kbrown.RecipeVault.domain.AddStepRequest;
import com.kbrown.RecipeVault.domain.CreateRecipeRequest;
import com.kbrown.RecipeVault.domain.RemoveStepRequest;
import com.kbrown.RecipeVault.domain.UpdateRecipeRequest;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.InstructionStep;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.User;

public interface RecipeService {
    Recipe createRecipe(UUID userId, CreateRecipeRequest recipe);

    Optional<Recipe> getRecipeForUser(UUID userId, UUID recipeId);

    Recipe updateRecipeForUser(UUID userId, UUID recipeId, UpdateRecipeRequest recipe);

    void deleteRecipeForUser(UUID userId, UUID recipeId);

    // Page<Recipe> listRecipesForUser(UUID userId, Pageable pageable);

    Optional<Recipe> getPublishedRecipe(UUID recipeId);

    Page<Recipe> listPublishedRecipes(Pageable pageable);

    Page<Recipe> listPublishedRecipesForUser(Pageable pageable, UUID userId);

    Page<Recipe> listDraftsForUser(Pageable pageable, UUID userId);

    Recipe addStep(UUID userId, UUID recipeId, AddStepRequest request);

    Recipe removeStep(UUID userId, UUID recipeId, UUID stepId);

    // void addIngredientToRecipe(UUID recipeId, UUID ingredientId, UUID userId);

    // void removeIngredientFromRecipe(Recipe recipe, Ingredient ingredient);
}
