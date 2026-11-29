package com.kbrown.RecipeVault.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.kbrown.RecipeVault.domain.CreateIngredientRequest;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.exceptions.IngredientNotFoundException;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.services.IngredientService;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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
        Ingredient ingredient = ingredientRepository.findById(ingredientId)
            .orElseThrow(() -> new IngredientNotFoundException(String.format("Ingredient with ID '%s' not found", ingredientId)));

        ingredientRepository.delete(ingredient);
    }

    @Override
    public Page<Ingredient> listIngredients(Pageable pageable) {
        return ingredientRepository.findAll(pageable);
    }

    @Override 
    public Page<Ingredient> searchIngredients(String query, Pageable pageable) {
        System.out.println("SearchIngredientsCalled");

        return ingredientRepository.findByNameContainingIgnoreCase(query, pageable);
    }

    @Override 
    @Transactional 
    public Ingredient findOrCreate(String rawName) {
        String name = rawName.trim().replaceAll("\\s+", " ");
        return ingredientRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> ingredientRepository.save(new Ingredient(null, name, null, null)));
    }
}
