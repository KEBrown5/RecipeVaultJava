package com.kbrown.RecipeVault.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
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
import com.kbrown.RecipeVault.exceptions.RecipeNotFoundException;
import com.kbrown.RecipeVault.mappers.RecipeMapper;
import com.kbrown.RecipeVault.services.ImageStorageService;
import com.kbrown.RecipeVault.services.RecipeService;
import com.kbrown.RecipeVault.services.UserService;

import jakarta.validation.Valid;

@CrossOrigin 
@RestController 
@RequestMapping (path = "/api/v1/recipes")
public class RecipeController {
    private final RecipeService recipeService;
    private final RecipeMapper recipeMapper;
    private final UserService userService;
    private final ImageStorageService imageStorageService;

    public RecipeController(RecipeService recipeService, RecipeMapper recipeMapper, UserService userService,
            ImageStorageService imageStorageService) {
        this.recipeMapper = recipeMapper;
        this.recipeService = recipeService;
        this.userService = userService;
        this.imageStorageService = imageStorageService;
    }

    // Request attribute is an attribute set elsewhere (such as by filters) that stores
    // relevant information - in this case the user ID
    // Multipart request: a "recipe" part holding the recipe JSON, and an optional "image" part holding the file
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CreateRecipeResponseDto> createRecipe(
            @RequestAttribute UUID userId,
            @Valid @RequestPart("recipe") CreateRecipeRequestDto dto,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        CreateRecipeRequest createRecipeRequest = recipeMapper.fromCreateRecipeRequestDto(dto);

        // The image URL is always set by the server, never taken from the client
        String imageUrl = (image != null && !image.isEmpty()) ? imageStorageService.store(image) : null;
        createRecipeRequest.setImageUrl(imageUrl);

        Recipe createdRecipe;
        try {
            createdRecipe = recipeService.createRecipe(userId, createRecipeRequest);
        } catch (RuntimeException ex) {
            // Recipe wasn't saved, so don't leave its image behind
            imageStorageService.deleteByUrl(imageUrl);
            throw ex;
        }

        CreateRecipeResponseDto responseDto = recipeMapper.toCreateRecipeResponseDto(createdRecipe);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    // Update the given recipe for the currently authenticated user.
    // Multipart like create: a "recipe" part holding the JSON, and an optional "image" part.
    // Without an image the recipe keeps its current one; with one, the old file is replaced
    @PutMapping(path = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RecipeDto> updateRecipe(
            @PathVariable UUID id,
            @RequestAttribute UUID userId,
            @Valid @RequestPart("recipe") UpdateRecipeRequestDto dto,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        UpdateRecipeRequest updateRecipeRequest = recipeMapper.fromUpdateRecipeRequestDto(dto);

        // Remember the current image so it can be deleted once the new one is saved.
        // Also 404s before storing a file for a recipe that doesn't exist
        String oldImageUrl = recipeService.getRecipeForUser(userId, id)
            .orElseThrow(() -> new RecipeNotFoundException(String.format("Recipe with ID '%s' not found", id)))
            .getImageUrl();

        // The image URL is always set by the server, never taken from the client
        String newImageUrl = (image != null && !image.isEmpty()) ? imageStorageService.store(image) : null;
        updateRecipeRequest.setImageUrl(newImageUrl);

        Recipe updatedRecipe;
        try {
            updatedRecipe = recipeService.updateRecipeForUser(userId, id, updateRecipeRequest);
        } catch (RuntimeException ex) {
            // Recipe wasn't updated, so don't leave the new image behind
            imageStorageService.deleteByUrl(newImageUrl);
            throw ex;
        }

        // Only delete the old file after the update has been saved
        if (newImageUrl != null) {
            imageStorageService.deleteByUrl(oldImageUrl);
        }

        return ResponseEntity.ok(recipeMapper.toRecipeDto(updatedRecipe));
    }

    // Delete the given recipe for the currently authenticated user
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable UUID id, @RequestAttribute UUID userId) {
        recipeService.deleteRecipeForUser(userId, id);
        return ResponseEntity.noContent().build();
    }

    // Retrieve all published recipes for the current user
    @GetMapping 
    public ResponseEntity<Page<RecipeDto>> getRecipes(@RequestAttribute UUID userId,
            @RequestParam(required = false) UUID tagId, Pageable pageable) {
        Page<Recipe> recipes = recipeService.listPublishedRecipesForUser(pageable, userId, tagId);

        return ResponseEntity.ok(recipes.map(recipeMapper::toRecipeDto));
    }

    // Retrieve a specific recipe: one of the current user's own, or any published public recipe.
    // userId is absent for logged-out visitors, who can only see published public recipes
    @GetMapping(path = "/{id}")
    public ResponseEntity<RecipeDto> getRecipe(@PathVariable UUID id, @RequestAttribute(required = false) UUID userId) {
        return recipeService.getViewableRecipe(userId, id).map(recipeMapper::toRecipeDto)
            .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Return all recipes with a draft status for a given user
    @GetMapping(path = "/drafts")
    public ResponseEntity<Page<RecipeDto>> getDrafts(@RequestAttribute UUID userId,
            @RequestParam(required = false) UUID tagId, Pageable pageable) {
        Page<Recipe> recipes = recipeService.listAllDraftsForUser(pageable, userId, tagId);

        return ResponseEntity.ok(recipes.map(recipeMapper::toRecipeDto));
    }

    // Retrieve published public recipes from other users.
    // userId is absent for logged-out visitors, who see every published public recipe
    @GetMapping(path = "/public")
    public ResponseEntity<Page<RecipeDto>> getPublicRecipes(@RequestAttribute(required = false) UUID userId, Pageable pageable) {
        Page<Recipe> recipes = recipeService.listAllPublicRecipes(userId, pageable);

        return ResponseEntity.ok(recipes.map(recipeMapper::toRecipeDto));
    }
}
