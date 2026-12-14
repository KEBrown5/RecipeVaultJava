package com.kbrown.RecipeVault.services.impl;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kbrown.RecipeVault.domain.AddStepRequest;
import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.CreateRecipeRequest;
import com.kbrown.RecipeVault.domain.CreateStepRequest;
import com.kbrown.RecipeVault.domain.RemoveStepRequest;
import com.kbrown.RecipeVault.domain.UpdateRecipeRequest;
import com.kbrown.RecipeVault.domain.dtos.recipeIngredientDtos.RecipeIngredientDto;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;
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


// @Service annotation lets Springboot know to create an instance on app startup
// and then register it to the application context. Once registered as a bean, it can
// be injected into other layers

// Service layer that handles both private and public recipe functions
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

    // A draft can never be public, so saving one always makes it private
    private static PublicityStatusEnum resolvePublicity(DraftStatusEnum status, PublicityStatusEnum requested) {
        return status == DraftStatusEnum.DRAFT ? PublicityStatusEnum.PRIVATE : requested;
    }

    /// Private recipe methods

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
        createdRecipe.setPublicity(resolvePublicity(recipe.getStatus(), recipe.getPublicity()));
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
        existingRecipe.setPublicity(resolvePublicity(recipe.getStatus(), recipe.getPublicity()));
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
        // Missing and "belongs to another user" both 404, matching update
        Recipe recipe = getRecipeForUser(userId, recipeId)
            .orElseThrow(() -> new RecipeNotFoundException(String.format("Recipe with ID '%s' not found", recipeId)));

        recipeRepository.delete(recipe);
    }

    // List all of a user's recipes where the status is DRAFT.
    @Override
    @Transactional(readOnly = true)
    public Page<Recipe> listDraftsForUser(UUID userId, UUID tagId, String query, Pageable pageable) {
        return recipeRepository.findByPublisherIdAndStatusAndTagsIdAndQuery(userId, DraftStatusEnum.DRAFT, tagId, query, pageable);

        // return listRecipesForUserByStatus(DraftStatusEnum.DRAFT, userId, tagId, null, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Recipe> listPublishedRecipesForUser(Pageable pageable, UUID userId, UUID tagId, String query) {
        return recipeRepository.findByPublisherIdAndStatusAndTagsIdAndQuery(userId, DraftStatusEnum.PUBLISHED, tagId, query, pageable);

        // return listRecipesForUserByStatus(DraftStatusEnum.PUBLISHED, userId, tagId, query, pageable);
    }

    // Get a recipe for the current user
    @Override
    @Transactional(readOnly = true)
    public Optional<Recipe> getRecipeForUser(UUID userId, UUID recipeId) {
        return recipeRepository.findByPublisherIdAndId(userId, recipeId);
    }

    // End of private recipe methods

    // Start of public recipe methods  
    @Override
    @Transactional(readOnly = true)
    public Page<Recipe> listAllPublicRecipes(UUID tagId, String search, Pageable pageable) {
        return recipeRepository.findByStatusAndPublicityAndTagsIdAndQuery(DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PUBLIC, tagId, search, pageable);
    }

    // TODO
    // @Override
    // public Optional<Recipe> getPublishedRecipe(UUID recipeId) {
    //     return recipeRepository.findByIdAndStatus(recipeId, DraftStatusEnum.PUBLISHED);
    // }

    // Get a recipe the current user is allowed to view: any of their own recipes,
    // or another user's recipe that is both published and public.
    // Edits and deletes still go through getRecipeForUser, so only the owner can change it.
    // userId is null for logged-out visitors, so they skip straight to the public lookup
    // @Override
    // public Optional<Recipe> getViewableRecipe(UUID userId, UUID recipeId) {
    //     Optional<Recipe> ownRecipe = userId == null ? Optional.empty() : getRecipeForUser(userId, recipeId);

    //     return ownRecipe
    //         .or(() -> recipeRepository.findByIdAndStatusAndPublicity(recipeId, DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PUBLIC));
    // }

    // Mirrors getViewableRecipe: owners can see any of their images, everyone else
    // only images of published public recipes. Images with no recipe are never viewable
    @Override
    @Transactional(readOnly = true)
    public boolean canViewImage(UUID userId, String imageUrl) {
        if (userId != null && recipeRepository.existsByImageUrlAndPublisherId(imageUrl, userId)) {
            return true;
        }

        return recipeRepository.existsByImageUrlAndStatusAndPublicity(imageUrl, DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PUBLIC);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Recipe> getPublicRecipe(UUID recipeId) {
        return recipeRepository.findByIdAndStatusAndPublicity(recipeId, DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PUBLIC);
    }
}
