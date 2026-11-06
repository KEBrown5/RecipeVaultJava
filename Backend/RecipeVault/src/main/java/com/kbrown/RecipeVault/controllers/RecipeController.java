package com.kbrown.RecipeVault.controllers;

import static com.kbrown.RecipeVault.util.JwtUtil.parseUserId;

import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kbrown.RecipeVault.domain.CreateRecipeRequest;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.CreateRecipeRequestDto;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.CreateRecipeResponseDto;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.RecipeDto;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.mappers.RecipeMapper;
import com.kbrown.RecipeVault.services.RecipeService;

import jakarta.validation.Valid;

// @CrossOrigin 
// @RestController 
// @RequestMapping (path = "/api/v1/recipes")
// public class RecipeController {
//     private final RecipeService recipeService;
//     private final RecipeMapper recipeMapper;

//     public RecipeController(RecipeService recipeService, RecipeMapper recipeMapper) {
//         this.recipeMapper = recipeMapper;
//         this.recipeService = recipeService;
//     }

//     @PostMapping 
//     public ResponseEntity<CreateRecipeResponseDto> createRecipe(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateRecipeRequestDto dto) {
//         CreateRecipeRequest request = recipeMapper.fromCreateRecipeRequestDto(dto);
//         UUID userId = parseUserId(jwt);

//         Recipe createdRecipe = recipeService.createRecipe(userId, request);

//         CreateRecipeResponseDto response = recipeMapper.toCreateRecipeResponseDto(createdRecipe);

//         return new ResponseEntity<>(response, HttpStatus.CREATED);
//     }

//     // Retrieves a specific recipe
//     @GetMapping(path = "/{id}")
//     public ResponseEntity<GetRecipeDetailsResponseDto> getRecipe(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID recipeId) {
//         UUID userId = parseUserId(jwt);

//         return recipeService.getRecipeForUser(userId, recipeId).map(recipeMapper::toGetRecipeDetailsResponseDto)
//             .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
//     }

//     // Lists all recipes for the current user
//     @GetMapping 
//     public ResponseEntity<Page<RecipeDto>> listRecipes(@AuthenticationPrincipal Jwt jwt, Pageable pageable) {
//         UUID userId = parseUserId(jwt);
//         Page<Recipe> recipes = recipeService.listRecipesForUser(userId, pageable);
//         return ResponseEntity.ok(recipes.map(recipeMapper::toListRecipeResponseDto));
//     }

//     @DeleteMapping(path = "/{id}")
//     public ResponseEntity<Void> deleteRecipe(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
//         UUID userId = parseUserId(jwt);

//         recipeService.deleteRecipeForUser(userId, id);

//         return ResponseEntity.noContent().build();
//     }
// }
