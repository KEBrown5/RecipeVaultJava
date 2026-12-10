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
import com.kbrown.RecipeVault.domain.entities.Step;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.User;

public interface RecipeService {
    // Start of private recipe methods - requires userId 
    Recipe createRecipe(UUID userId, CreateRecipeRequest recipe);

    Recipe updateRecipeForUser(UUID userId, UUID recipeId, UpdateRecipeRequest recipe);

    void deleteRecipeForUser(UUID userId, UUID recipeId);

    // Gets a user's private, published recipes. tagId is optional; when set, only recipes with that tag are returned
    Page<Recipe> listPublishedRecipesForUser(Pageable pageable, UUID userId, UUID tagId, String query);

    // Gets a user's private, draft recipes. tagId is optional; when set, only recipes with that tag are returned
    Page<Recipe> listDraftsForUser(UUID userId, UUID tagId, String query, Pageable pageable);

    // Get a specified recipe for the user
    Optional<Recipe> getRecipeForUser(UUID userId, UUID recipeId);

    // End of private recipe methods

    // Start of public recipe methods - does not require userId

    // Gets published public recipes for display on the public page
    Page<Recipe> listAllPublicRecipes(UUID tagId, String search, Pageable pageable);

    // Get a specified public recipe
    Optional<Recipe> getPublicRecipe(UUID recipeId);

    // Optional<Recipe> getViewableRecipe(UUID userId, UUID recipeId);

    // Optional<Recipe> getPublishedRecipe(UUID recipeId);

    // True if the image belongs to a recipe the user can view (same rules as getViewableRecipe).
    // userId is null for logged-out visitors
    boolean canViewImage(UUID userId, String imageUrl);
}
