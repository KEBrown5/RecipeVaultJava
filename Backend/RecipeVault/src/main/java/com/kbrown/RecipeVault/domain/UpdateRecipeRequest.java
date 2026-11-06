package com.kbrown.RecipeVault.domain;

import java.util.UUID;

import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;

public class UpdateRecipeRequest {

    public UpdateRecipeRequest() {

    }

    public UpdateRecipeRequest(UUID id, String title, String description, int servings, int prepTime, int cookTime,
            String imageUrl, DraftStatusEnum status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.servings = servings;
        this.prepTime = prepTime;
        this.cookTime = cookTime;
        this.imageUrl = imageUrl;
        this.status = status;
    }

    private UUID id;
    private String title;
    private String description;
    private int servings;
    private int prepTime;
    private int cookTime;
    private String imageUrl;
    private DraftStatusEnum status;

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

    public DraftStatusEnum getStatus() {
        return status;
    }

    public void setStatus(DraftStatusEnum status) {
        this.status = status;
    }
}
