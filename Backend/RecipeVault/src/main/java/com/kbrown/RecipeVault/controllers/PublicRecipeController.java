package com.kbrown.RecipeVault.controllers;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import com.kbrown.RecipeVault.domain.dtos.recipeDtos.RecipeDto;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.mappers.RecipeMapper;
import com.kbrown.RecipeVault.services.RecipeService;


// Public controller for recipes that are viewable by anyone, including logged-out visitors
// Does not require a userId request attribute

@CrossOrigin 
@RestController 
@RequestMapping (path = "/api/v1/public/recipes")
public class PublicRecipeController {
    private final RecipeService recipeService;
    private final RecipeMapper recipeMapper;

    public PublicRecipeController(RecipeService recipeService, RecipeMapper recipeMapper) {
        this.recipeMapper = recipeMapper;
        this.recipeService = recipeService;
    }

    // Get a public, published recipe by its ID
    // Returns a 200 OK with the recipe if found, or a 404 Not Found if not found or not public
    @GetMapping(path = "/{id}")
    public ResponseEntity<RecipeDto> getPublicRecipe(@PathVariable UUID id) {
        return recipeService.getPublicRecipe(id)
                .map(recipeMapper::toRecipeDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Retrieve all published public recipes from all users
    @GetMapping
    public ResponseEntity<Page<RecipeDto>> getPublicRecipes(
            @RequestParam(required = false) UUID tagId,
            @RequestParam(required = false) String search,
            Pageable pageable) 
        {
        Page<Recipe> recipes = recipeService.listAllPublicRecipes(tagId, search, pageable);

        return ResponseEntity.ok(recipes.map(recipeMapper::toRecipeDto));
    }
}
