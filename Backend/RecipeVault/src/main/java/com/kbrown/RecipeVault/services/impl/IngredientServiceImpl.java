package com.kbrown.RecipeVault.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.kbrown.RecipeVault.domain.CreateIngredientRequest;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.services.IngredientService;

@Service 
public class IngredientServiceImpl implements IngredientService {
    private final IngredientRepository ingredientRepository;

    public IngredientServiceImpl(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @Override 
    public Ingredient createIngredient(CreateIngredientRequest request) {
        // TODO - May want to implement normalization in the future
        // String name = request.getName().trim();
        // if (ingredientRepository.existsByNameIgnoreCase(name)) {
        //     throw new Exception();
        // }

        Ingredient ingredient = new Ingredient();
        ingredient.setName(request.getName());
        if (request.getNotes() != null) {
            ingredient.setNotes(request.getNotes());
        }

        return ingredientRepository.save(ingredient);
    }

    @Override 
    public void deleteIngredient(UUID ingredientId) {
        Ingredient ingredient = ingredientRepository.findById(ingredientId).orElseThrow();

        ingredientRepository.delete(ingredient);
    }

    @Override
    public List<Ingredient> listIngredients() {
        return ingredientRepository.findAll();
    }
}
