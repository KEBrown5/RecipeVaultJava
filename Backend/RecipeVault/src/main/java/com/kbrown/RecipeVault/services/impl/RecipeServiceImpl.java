package com.kbrown.RecipeVault.services.impl;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.kbrown.RecipeVault.domain.AddStepRequest;
import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.CreateRecipeRequest;
import com.kbrown.RecipeVault.domain.CreateStepRequest;
import com.kbrown.RecipeVault.domain.RemoveStepRequest;
import com.kbrown.RecipeVault.domain.UpdateRecipeRequest;
import com.kbrown.RecipeVault.domain.dtos.recipeIngredientDtos.CreateRecipeIngredientRequestDto;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.Step;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.RecipeNotFoundException;
import com.kbrown.RecipeVault.exceptions.RecipeUpdateException;
import com.kbrown.RecipeVault.exceptions.StepNotFoundException;
import com.kbrown.RecipeVault.exceptions.UserNotFoundException;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeIngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.IngredientService;
import com.kbrown.RecipeVault.services.RecipeService;
import com.kbrown.RecipeVault.services.TagService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;


// @Service annotation lets Springboot know to create an instance on app startup
// and then register it to the application context. Once registered as a bean, it can
// be injected into other layers

@Service 
public class RecipeServiceImpl implements RecipeService {
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;
    private final IngredientService ingredientService;
    private final IngredientRepository ingredientRepository;
    private final RecipeIngredientRepository recipeIngredientRepository;
    private final TagService tagService;

    public RecipeServiceImpl(RecipeRepository recipeRepository, UserRepository userRepository,
            IngredientService ingredientService, IngredientRepository ingredientRepository,
            RecipeIngredientRepository recipeIngredientRepository, TagService tagService) {
        this.recipeRepository = recipeRepository;
        this.userRepository = userRepository;
        this.ingredientService = ingredientService;
        this.ingredientRepository = ingredientRepository;
        this.recipeIngredientRepository = recipeIngredientRepository;
        this.tagService = tagService;
    }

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
        createdRecipe.setPublicity(recipe.getPublicity());
        createdRecipe.setTags(tagService.getTagsForUserByIds(userId, recipe.getTagIds()));

        int stepCount = 1;
        for (CreateStepRequest request : recipe.getSteps()) {
            Step step = new Step();
            step.setName(request.getName());
            step.setDescription(request.getDescription());
            step.setStepNumber(stepCount);
            step.setRecipe(createdRecipe);
            stepCount++;

            createdRecipe.getSteps().add(step);
        }
        
        for (CreateRecipeIngredientRequest request : recipe.getRecipeIngredients()) {
            Ingredient ingredient = ingredientService.findOrCreate(request.getName());

            RecipeIngredient ri = new RecipeIngredient(createdRecipe, ingredient);
            ri.setQuantity(request.getQuantity());
            ri.setUnit(request.getUnit());
            createdRecipe.getRecipeIngredients().add(ri);
        }

        createdRecipe.setPublisher(user);

        return recipeRepository.save(createdRecipe);
    }

    @Override
    @Transactional 
    public Recipe updateRecipeForUser(UUID userId, UUID recipeId, UpdateRecipeRequest recipe) {
        Recipe existingRecipe = recipeRepository.findByPublisherIdAndId(userId, recipeId)
            .orElseThrow(() -> new RecipeNotFoundException(String.format("Recipe with ID '%s' not found", recipeId)));

        existingRecipe.setTitle(recipe.getTitle());
        existingRecipe.setDescription(recipe.getDescription());
        existingRecipe.setServings(recipe.getServings());
        existingRecipe.setPrepTime(recipe.getPrepTime());
        existingRecipe.setCookTime(recipe.getCookTime());
        // imageUrl is only set when a new image was uploaded; otherwise keep the current one
        if (recipe.getImageUrl() != null) {
            existingRecipe.setImageUrl(recipe.getImageUrl());
        }
        existingRecipe.setStatus(recipe.getStatus());
        existingRecipe.setPublicity(recipe.getPublicity());
        existingRecipe.setTags(tagService.getTagsForUserByIds(userId, recipe.getTagIds()));

        existingRecipe.getSteps().clear();
        existingRecipe.getRecipeIngredients().clear();
        recipeRepository.flush(); // May not need

        int stepCount = 1;
        for (CreateStepRequest request : recipe.getSteps()) {
            Step step = new Step();
            step.setName(request.getName());
            step.setDescription(request.getDescription());
            step.setStepNumber(stepCount);
            step.setRecipe(existingRecipe);
            stepCount++;

            existingRecipe.getSteps().add(step);
        }

        for (CreateRecipeIngredientRequest request : recipe.getRecipeIngredients()) {          
            Ingredient ingredient = ingredientService.findOrCreate(request.getName());

            RecipeIngredient ri = new RecipeIngredient(existingRecipe, ingredient);
            ri.setQuantity(request.getQuantity());
            ri.setUnit(request.getUnit());
            existingRecipe.getRecipeIngredients().add(ri);
        }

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

    @Override
    @Transactional 
    public Recipe addStep(UUID userId, UUID recipeId, AddStepRequest request) {
        Recipe recipe = recipeRepository.findByPublisherIdAndId(userId, recipeId)
            .orElseThrow(() -> new RecipeNotFoundException(String.format("Recipe with ID '%s' not found", recipeId)));

        Step step = new Step();
        step.setDescription(request.getDescription());
        step.setStepNumber(recipe.getSteps().size() + 1);
        step.setRecipe(recipe);

        recipe.getSteps().add(step);

        return recipeRepository.save(recipe);
    }

    @Override 
    @Transactional 
    public Recipe removeStep(UUID userId, UUID recipeId, UUID stepId) {
        Recipe recipe = recipeRepository.findByPublisherIdAndId(userId, recipeId)
            .orElseThrow(() -> new RecipeNotFoundException(String.format("Recipe with ID '%s' not found", recipeId)));

        Step step = recipe.getSteps().stream()
            .filter(s -> s.getId().equals(stepId)).findFirst()
            .orElseThrow(() -> new StepNotFoundException(String.format("Step with ID '%s' not found", stepId)));

        recipe.getSteps().remove(step);  
        step.setRecipe(null);  

        for (int x = 0; x < recipe.getSteps().size(); x++) {
            recipe.getSteps().get(x).setStepNumber(x + 1);
        }

        return recipeRepository.save(recipe);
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
