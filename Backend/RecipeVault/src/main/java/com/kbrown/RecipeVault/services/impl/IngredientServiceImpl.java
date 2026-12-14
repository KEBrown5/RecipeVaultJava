package com.kbrown.RecipeVault.services.impl;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kbrown.RecipeVault.domain.CreateIngredientRequest;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.exceptions.DuplicateIngredientException;
import com.kbrown.RecipeVault.exceptions.IngredientNotFoundException;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.services.IngredientService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service 
public class IngredientServiceImpl implements IngredientService {
    private final IngredientRepository ingredientRepository;

    public IngredientServiceImpl(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @Override 
    @Transactional
    public Ingredient createIngredient(CreateIngredientRequest request) {
        String name = normalizeName(request.getName());

        if (ingredientRepository.findByNameIgnoreCase(name).isPresent()) {
            throw new DuplicateIngredientException("Ingredient already exists");
        }

        Ingredient ingredient = new Ingredient();
        ingredient.setName(name);

        return ingredientRepository.save(ingredient);
    }

    @Override 
    @Transactional
    public void deleteIngredient(UUID ingredientId) {
        Ingredient ingredient = ingredientRepository.findById(ingredientId)
            .orElseThrow(() -> new IngredientNotFoundException(String.format("Ingredient with ID '%s' not found", ingredientId)));

        ingredientRepository.delete(ingredient);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Ingredient> listIngredients(Pageable pageable) {
        return ingredientRepository.findAll(pageable);
    }

    @Override 
    @Transactional(readOnly = true)
    public Page<Ingredient> searchIngredients(String query, Pageable pageable) {
        System.out.println("SearchIngredientsCalled");

        return ingredientRepository.findByNameContainingIgnoreCase(query, pageable);
    }

    // Locale.ROOT sets the lowercase function to use a server standard instead of the user's
    // This is irrelevant 99.9% of the time, but could cause issues if users from certain countries
    // with different standards would use the app
    
    // The Regex here is used to replace blocks of whitespace with a single space
    // Ex. "a   b" -> "a b"
    private static String normalizeName(String raw) {
        return raw.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    @Override 
    @Transactional
    public Ingredient findOrCreate(String rawName) {
        String name = normalizeName(rawName);
        return ingredientRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> ingredientRepository.save(new Ingredient(null, name, null)));
    }
}
