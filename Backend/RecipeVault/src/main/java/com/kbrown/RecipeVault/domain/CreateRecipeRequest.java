package com.kbrown.RecipeVault.domain;

import java.util.List;

import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.InstructionStep;
import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;

public class CreateRecipeRequest {

    public CreateRecipeRequest() {

    }

    public CreateRecipeRequest(String title, String description, int servings, int prepTime, int cookTime,
            String imageUrl, DraftStatusEnum status, PublicityStatusEnum publicity,
            List<CreateInstructionStepRequest> steps, List<CreateRecipeIngredientRequest> recipeIngredients,
            List<CreateTagRequest> tags) {
        this.title = title;
        this.description = description;
        this.servings = servings;
        this.prepTime = prepTime;
        this.cookTime = cookTime;
        this.imageUrl = imageUrl;
        this.status = status;
        this.publicity = publicity;
        this.steps = steps;
        this.recipeIngredients = recipeIngredients;
        this.tags = tags;
    }

    private String title;
    private String description;
    private int servings;
    private int prepTime;
    private int cookTime;
    private String imageUrl;
    private DraftStatusEnum status;
    private PublicityStatusEnum publicity;
    private List<CreateInstructionStepRequest> steps;
    private List<CreateRecipeIngredientRequest> recipeIngredients;
    private List<CreateTagRequest> tags;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public int getPrepTime() {
        return prepTime;
    }

    public void setPrepTime(int prepTime) {
        this.prepTime = prepTime;
    }

    public int getCookTime() {
        return cookTime;
    }

    public void setCookTime(int cookTime) {
        this.cookTime = cookTime;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public DraftStatusEnum getStatus() {
        return status;
    }

    public void setStatus(DraftStatusEnum status) {
        this.status = status;
    }

    public PublicityStatusEnum getPublicity() {
        return publicity;
    }

    public void setPublicity(PublicityStatusEnum publicity) {
        this.publicity = publicity;
    }

    public List<CreateInstructionStepRequest> getSteps() {
        return steps;
    }

    public void setSteps(List<CreateInstructionStepRequest> steps) {
        this.steps = steps;
    }

    public List<CreateRecipeIngredientRequest> getRecipeIngredients() {
        return recipeIngredients;
    }

    public void setRecipeIngredients(List<CreateRecipeIngredientRequest> recipeIngredients) {
        this.recipeIngredients = recipeIngredients;
    }

    public List<CreateTagRequest> getTags() {
        return tags;
    }

    public void setTags(List<CreateTagRequest> tags) {
        this.tags = tags;
    }
}
