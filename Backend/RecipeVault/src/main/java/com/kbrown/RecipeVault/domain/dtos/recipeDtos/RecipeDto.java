package com.kbrown.RecipeVault.domain.dtos.recipeDtos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.kbrown.RecipeVault.domain.dtos.authDtos.UserDto;
import com.kbrown.RecipeVault.domain.dtos.recipeIngredientDtos.RecipeIngredientDto;
import com.kbrown.RecipeVault.domain.dtos.tagDtos.TagDto;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;

public class RecipeDto {

    public RecipeDto() {

    }

    public RecipeDto(UUID id, String title, String description, int servings, int prepTime, int cookTime,
            String imageUrl, UserDto publisher, LocalDateTime createdAt, LocalDateTime updatedAt,
            DraftStatusEnum status, PublicityStatusEnum publicity, List<TagDto> tags, List<StepDto> steps,
            List<RecipeIngredientDto> recipeIngredients) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.servings = servings;
        this.prepTime = prepTime;
        this.cookTime = cookTime;
        this.imageUrl = imageUrl;
        this.publisher = publisher;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.status = status;
        this.publicity = publicity;
        this.tags = tags;
        this.steps = steps;
        this.recipeIngredients = recipeIngredients;
    }

    private UUID id;
    private String title;
    private String description;
    private int servings;
    private int prepTime;
    private int cookTime;
    private String imageUrl;
    private UserDto publisher;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private DraftStatusEnum status;
    private PublicityStatusEnum publicity;
    private List<TagDto> tags;
    private List<StepDto> steps;
    private List<RecipeIngredientDto> recipeIngredients;
    
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public DraftStatusEnum getStatus() {
        return status;
    }

    public void setStatus(DraftStatusEnum status) {
        this.status = status;
    }

    public UserDto getPublisher() {
        return publisher;
    }

    public void setPublisher(UserDto publisher) {
        this.publisher = publisher;
    }

    public PublicityStatusEnum getPublicity() {
        return publicity;
    }

    public void setPublicity(PublicityStatusEnum publicity) {
        this.publicity = publicity;
    }

    public List<TagDto> getTags() {
        return tags;
    }

    public void setTags(List<TagDto> tags) {
        this.tags = tags;
    }

    public List<StepDto> getSteps() {
        return steps;
    }

    public void setSteps(List<StepDto> steps) {
        this.steps = steps;
    }

    public List<RecipeIngredientDto> getRecipeIngredients() {
        return recipeIngredients;
    }

    public void setRecipeIngredients(List<RecipeIngredientDto> recipeIngredients) {
        this.recipeIngredients = recipeIngredients;
    }

    
}
