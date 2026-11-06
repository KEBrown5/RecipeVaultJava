package com.kbrown.RecipeVault.services;

import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.Recipe;

public interface RecipeIngredientService {
    void addIngredientToRecipe(Recipe recipe, Ingredient ingredient);

    void removeIngredientFromRecipe(Recipe recipe, Ingredient ingredient);
}
