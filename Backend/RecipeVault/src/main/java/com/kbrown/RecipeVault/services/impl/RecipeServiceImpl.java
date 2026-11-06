package com.kbrown.RecipeVault.services.impl;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.kbrown.RecipeVault.domain.CreateRecipeRequest;
import com.kbrown.RecipeVault.domain.UpdateRecipeRequest;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.RecipeUpdateException;
import com.kbrown.RecipeVault.exceptions.UserNotFoundException;
import com.kbrown.RecipeVault.repositories.RecipeRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.RecipeService;

import jakarta.transaction.Transactional;


// @Service annotation lets Springboot know to create an instance on app startup
// and then register it to the application context. Once registered as a bean, it can
// be injected into other layers

@Service 
public class RecipeServiceImpl implements RecipeService {
    public RecipeServiceImpl(RecipeRepository recipeRepository, UserRepository userRepository) {
        this.recipeRepository = recipeRepository;
        this.userRepository = userRepository;
    }

    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    @Override 
    @Transactional 
    public Recipe createRecipe(UUID userId, CreateRecipeRequest recipe) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(String.format("User with ID '%s' not found",userId)));

        Recipe createdRecipe = new Recipe();

        createdRecipe.setTitle(recipe.getTitle());
        createdRecipe.setDescription(recipe.getDescription());
        createdRecipe.setServings(recipe.getServings());
        createdRecipe.setPrepTime(recipe.getPrepTime());
        createdRecipe.setCookTime(recipe.getCookTime());
        createdRecipe.setImageUrl(recipe.getImageUrl());
        createdRecipe.setStatus(recipe.getStatus());
        createdRecipe.setPublisher(user);

        return recipeRepository.save(createdRecipe);
    }

    @Override
    @Transactional 
    public Recipe updateRecipeForUser(UUID userId, UUID recipeId, UpdateRecipeRequest recipe) {
        if (null == recipe.getId()) {
            throw new RecipeUpdateException("Recipe ID cannot be null");
        }

        if (!recipeId.equals(recipe.getId())) {
            throw new RecipeUpdateException("Cannot update recipe ID");
        }

        Recipe existingRecipe = recipeRepository.findByPublisherIdAndId(userId, recipeId).orElseThrow();

        existingRecipe.setTitle(recipe.getTitle());
        existingRecipe.setDescription(recipe.getDescription());
        existingRecipe.setServings(recipe.getServings());
        existingRecipe.setPrepTime(recipe.getPrepTime());
        existingRecipe.setCookTime(recipe.getCookTime());
        existingRecipe.setImageUrl(recipe.getImageUrl());
        existingRecipe.setStatus(recipe.getStatus());

        return recipeRepository.save(existingRecipe);
    }

    @Override
    @Transactional 
    public void deleteRecipeForUser(UUID userId, UUID recipeId) {
        getRecipeForUser(userId, recipeId).ifPresent(recipeRepository::delete);
    }

    // May be useful for other users to find recipes published by an author
    @Override
    public Optional<Recipe> getPublishedRecipe(UUID recipeId) {
        return recipeRepository.findByIdAndStatus(recipeId, DraftStatusEnum.PUBLISHED);
    }

    // Get a recipe for the current user
    @Override
    public Optional<Recipe> getRecipeForUser(UUID userId, UUID recipeId) {
        return recipeRepository.findByPublisherIdAndId(userId, recipeId);
    }

    // List all published recipes for the current user
    @Override 
    public Page<Recipe> listPublishedRecipesForUser(Pageable pageable, UUID userId) {
        return recipeRepository.findByStatusAndPublisherId(DraftStatusEnum.PUBLISHED, userId, pageable);
    }

    // List all draft recipes for the current user
    @Override 
    public Page<Recipe> listDraftsForUser(Pageable pageable, UUID userId) {
        return recipeRepository.findByStatusAndPublisherId(DraftStatusEnum.DRAFT, userId, pageable);
    }

    // List all published recipes that are public
    @Override
    public Page<Recipe> listPublishedRecipes(Pageable pageable) {
        return recipeRepository.findByStatus(DraftStatusEnum.PUBLISHED, pageable);
    }

    // @Override
    // public Page<Recipe> listRecipesForUser(UUID userId, Pageable pageable) {
    //     return recipeRepository.findByPublisherId(userId, pageable);
    // }

    // @Override
    // public Page<Recipe> searchPublishedRecipes(String query, Pageable pageable) {
    //     return recipeRepository.searchRecipes(query, pageable);
    // } 
}
