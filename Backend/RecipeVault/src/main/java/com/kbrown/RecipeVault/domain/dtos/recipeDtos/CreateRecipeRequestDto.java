package com.kbrown.RecipeVault.domain.dtos.recipeDtos;

import org.hibernate.validator.constraints.Length;

import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;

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
            @NotNull(message = "Recipe status cannot be null") DraftStatusEnum status) {
        this.title = title;
        this.description = description;
        this.servings = servings;
        this.prepTime = prepTime;
        this.cookTime = cookTime;
        this.imageUrl = imageUrl;
        this.status = status;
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

    @NotNull(message = "Recipe status cannot be null")
    private DraftStatusEnum status;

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
}
