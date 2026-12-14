package com.kbrown.RecipeVault.services;

import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;

import java.util.List;
import java.util.UUID;

public interface RecipeIngredientService {
    List<RecipeIngredient> getIngredients(UUID recipeId);
}
