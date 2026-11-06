package com.kbrown.RecipeVault.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import com.kbrown.RecipeVault.domain.CreateRecipeRequest;
import com.kbrown.RecipeVault.domain.UpdateRecipeRequest;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.CreateRecipeRequestDto;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.CreateRecipeResponseDto;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.RecipeDto;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.UpdateRecipeRequestDto;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.mappers.RecipeMapper;
import com.kbrown.RecipeVault.services.RecipeService;
import com.kbrown.RecipeVault.services.UserService;

import jakarta.validation.Valid;

@CrossOrigin 
@RestController 
@RequestMapping (path = "/api/v1/recipes")
public class RecipeControllerTwo {
    private final RecipeService recipeService;
    private final RecipeMapper recipeMapper;
    private final UserService userService;

    public RecipeControllerTwo(RecipeService recipeService, RecipeMapper recipeMapper, UserService userService) {
        this.recipeMapper = recipeMapper;
        this.recipeService = recipeService;
        this.userService = userService;
    }

    // Request attribute is an attribute set elsewhere (such as by filters) that stores
    // relevant information - in this case the user ID
    @PostMapping
    public ResponseEntity<CreateRecipeResponseDto> createRecipe(@RequestAttribute UUID userId, @Valid @RequestBody CreateRecipeRequestDto dto) {
        CreateRecipeRequest createRecipeRequest = recipeMapper.fromCreateRecipeRequestDto(dto);
        Recipe createdRecipe = recipeService.createRecipe(userId, createRecipeRequest);
        CreateRecipeResponseDto responseDto = recipeMapper.toCreateRecipeResponseDto(createdRecipe);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    // Update the given recipe for the currently authenticated user
    @PutMapping(path = "/update/{id}")
    public ResponseEntity<RecipeDto> updateRecipe(@PathVariable UUID id, @RequestAttribute UUID userId, @Valid @RequestBody UpdateRecipeRequestDto dto) {
        UpdateRecipeRequest updateRecipeRequest = recipeMapper.fromUpdateRecipeRequestDto(dto);
        Recipe updatedRecipe = recipeService.updateRecipeForUser(userId, id, updateRecipeRequest);
        RecipeDto responseDto = recipeMapper.toRecipeDto(updatedRecipe);

        return ResponseEntity.ok(responseDto);
    }

    // Delete the given recipe for the currently authenticated user
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable UUID id, @RequestAttribute UUID userId) {
        recipeService.deleteRecipeForUser(userId, id);
        return ResponseEntity.noContent().build();
    }

    // Retrieve all published recipes for the current user
    @GetMapping 
    public ResponseEntity<Page<RecipeDto>> getRecipes(@RequestAttribute UUID userId, Pageable pageable) {
        Page<Recipe> recipes = recipeService.listPublishedRecipesForUser(pageable, userId);

        return ResponseEntity.ok(recipes.map(recipeMapper::toRecipeDto));
    }

    // Retrieve a speciifc recipe for the current logged in user
    @GetMapping(path = "/{id}")
    public ResponseEntity<RecipeDto> getRecipe(@PathVariable UUID id, @RequestAttribute UUID userId) {
        return recipeService.getRecipeForUser(userId, id).map(recipeMapper::toRecipeDto)
            .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Return all recipes with a draft status for a given user
    @GetMapping(path = "/drafts")
    public ResponseEntity<Page<RecipeDto>> getDrafts(@RequestAttribute UUID userId, Pageable pageable) {
        Page<Recipe> recipes = recipeService.listDraftsForUser(pageable, userId);

        return ResponseEntity.ok(recipes.map(recipeMapper::toRecipeDto));
    }

    // Retrieve all publicly listed recipes 
    @GetMapping(path = "/public")
    public ResponseEntity<Page<RecipeDto>> getPublicRecipes(Pageable pageable) {
        Page<Recipe> recipes = recipeService.listPublishedRecipes(pageable);

        return ResponseEntity.ok(recipes.map(recipeMapper::toRecipeDto));
    }
}
