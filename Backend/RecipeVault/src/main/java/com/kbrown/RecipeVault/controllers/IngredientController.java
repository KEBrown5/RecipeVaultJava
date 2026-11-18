package com.kbrown.RecipeVault.controllers;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kbrown.RecipeVault.domain.dtos.ingredientDtos.IngredientDto;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.mappers.IngredientMapper;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.services.IngredientService;

@CrossOrigin 
@RestController 
@RequestMapping (path = "/api/v1/ingredients")
public class IngredientController {
    private final IngredientService ingredientService;
    private final IngredientMapper ingredientMapper;

    public IngredientController(IngredientService ingredientService, IngredientMapper ingredientMapper) {
        this.ingredientService = ingredientService;
        this.ingredientMapper = ingredientMapper;
    }

    @GetMapping
    public ResponseEntity<Page<IngredientDto>> getIngredients(@RequestParam(required = false) String search, Pageable pageable) {
        Page<Ingredient> ingredients = (search == null || search.isBlank())
            ? ingredientService.listIngredients(pageable)
            : ingredientService.searchIngredients(search, pageable);


        return ResponseEntity.ok(ingredients.map(ingredientMapper::toIngredientDto));
    }
}
