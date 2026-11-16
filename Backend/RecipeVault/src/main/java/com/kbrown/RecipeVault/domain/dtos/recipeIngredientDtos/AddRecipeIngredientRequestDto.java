package com.kbrown.RecipeVault.domain.dtos.recipeIngredientDtos;

import java.util.UUID;

public class AddRecipeIngredientRequestDto {
    private UUID id;
    private int quantity;
    private String unit;

    public AddRecipeIngredientRequestDto() {
    }

    public AddRecipeIngredientRequestDto(UUID id, int quantity, String unit) {
        this.id = id;
        this.quantity = quantity;
        this.unit = unit;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }    
}
