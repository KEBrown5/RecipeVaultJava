package com.kbrown.RecipeVault.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredientId;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeIngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeRepository;
import com.kbrown.RecipeVault.services.RecipeIngredientService;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service 
public class RecipeIngredientServiceImpl implements RecipeIngredientService {

    private final RecipeIngredientRepository recipeIngredientRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeRepository recipeRepository;

    public RecipeIngredientServiceImpl(RecipeIngredientRepository recipeIngredientRepository,
            IngredientRepository ingredientRepository, RecipeRepository recipeRepository) {
        this.recipeIngredientRepository = recipeIngredientRepository;
        this.ingredientRepository = ingredientRepository;
        this.recipeRepository = recipeRepository;
    }

    // @Override
    // @Transactional 
    // public RecipeIngredient addIngredientToRecipe(UUID recipeId, UUID userId, CreateRecipeIngredientRequest request) {
    //     Recipe recipe = recipeRepository.findByPublisherIdAndId(userId, recipeId).orElseThrow();

    //     Ingredient ingredient = ingredientRepository.findById(request.getIngredientId()).orElseThrow();

    //     RecipeIngredientId id = new RecipeIngredientId(recipe.getId(), ingredient.getId());

    //     if (recipeIngredientRepository.existsById(id)) {
    //         // TODO - Update exception handling here
    //         // throw new Exception("Duplicate ingredient already on this recipe");
    //     }

    //     RecipeIngredient recipeIngredient = new RecipeIngredient(recipe, ingredient);
    //     recipeIngredient.setQuantity(request.getQuantity());
    //     recipeIngredient.setUnit(request.getUnit());

    //     return recipeIngredientRepository.save(recipeIngredient);
    // }

    // @Override 
    // public void removeIngredientFromRecipe(UUID recipeId, UUID ingredientId) {
    //     RecipeIngredientId id = new RecipeIngredientId(ingredientId, recipeId);

    //     if (!recipeIngredientRepository.existsById(id)) {
    //         // TODO - Add exception handling here
    //     }

    //     recipeIngredientRepository.deleteById(id);
    // }

    @Override 
    public List<RecipeIngredient> getIngredients(UUID recipeId) {
        return recipeIngredientRepository.findByIdRecipeId(recipeId);
    }
}
