package com.kbrown.RecipeVault.domain.dtos.recipeDtos;

import java.util.List;
import java.util.Set;

import org.hibernate.validator.constraints.Length;

import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.dtos.recipeIngredientDtos.CreateRecipeIngredientRequestDto;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.Step;
import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.Tag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CreateRecipeRequestDto {

    public CreateRecipeRequestDto() {

    }

    public CreateRecipeRequestDto(
            @NotBlank(message = "Recipe needs a title") @Length(max = 50, message = "Title cannot exceed 50 characters") String title,
            @Length(max = 250, message = "Description cannot exceed 250 characters") String description,
            @Positive int servings, @Positive int prepTime, @Positive int cookTime, String imageUrl,
            @NotNull(message = "Recipe draft status cannot be null") DraftStatusEnum status,
            @NotNull(message = "Recipe publicity status cannot be null") PublicityStatusEnum publicity,
            Set<@NotBlank @Length(max = 100, message = "Tag names cannot exceed 100 characters") String> tags, @Valid List<CreateStepRequestDto> steps,
            @Valid List<CreateRecipeIngredientRequestDto> recipeIngredients) {
        this.title = title;
        this.description = description;
        this.servings = servings;
        this.prepTime = prepTime;
        this.cookTime = cookTime;
        this.imageUrl = imageUrl;
        this.status = status;
        this.publicity = publicity;
        this.tags = tags;
        this.steps = steps;
        this.recipeIngredients = recipeIngredients;
    }

    @NotBlank(message = "Recipe needs a title")
    @Length(max = 50, message = "Title cannot exceed 50 characters")
    private String title;

    @Length(max = 250, message = "Description cannot exceed 250 characters")
    private String description;

    @Positive 
    private int servings;

    @Positive 
    private int prepTime;

    @Positive 
    private int cookTime;

    private String imageUrl;

    @NotNull(message = "Recipe draft status cannot be null")
    private DraftStatusEnum status;

    @NotNull(message = "Recipe publicity status cannot be null")
    private PublicityStatusEnum publicity;

    private Set<@NotBlank(message = "Tag names cannot be blank")
            @Length(max = 100, message = "Tag names cannot exceed 100 characters") 
            String> tags;

    @Valid 
    private List<CreateStepRequestDto> steps;

    @Valid 
    private List<CreateRecipeIngredientRequestDto> recipeIngredients;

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

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public List<CreateStepRequestDto> getSteps() {
        return steps;
    }

    public void setSteps(List<CreateStepRequestDto> steps) {
        this.steps = steps;
    }

    public List<CreateRecipeIngredientRequestDto> getRecipeIngredients() {
        return recipeIngredients;
    }

    public void setRecipeIngredients(List<CreateRecipeIngredientRequestDto> recipeIngredients) {
        this.recipeIngredients = recipeIngredients;
    }
}
