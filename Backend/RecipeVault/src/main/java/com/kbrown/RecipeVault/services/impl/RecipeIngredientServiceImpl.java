package com.kbrown.RecipeVault.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredientId;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeIngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeRepository;
import com.kbrown.RecipeVault.services.RecipeIngredientService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service 
public class RecipeIngredientServiceImpl implements RecipeIngredientService {

    private final RecipeIngredientRepository recipeIngredientRepository;

    public RecipeIngredientServiceImpl(RecipeIngredientRepository recipeIngredientRepository,
            IngredientRepository ingredientRepository, RecipeRepository recipeRepository) {
        this.recipeIngredientRepository = recipeIngredientRepository;
    }

    @Override 
    @Transactional(readOnly = true)
    public List<RecipeIngredient> getIngredients(UUID recipeId) {
        return recipeIngredientRepository.findByIdRecipeId(recipeId);
    }
}
