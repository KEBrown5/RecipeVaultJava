package com.kbrown.RecipeVault.domain;

import java.util.UUID;

public class CreateRecipeIngredientRequest {
    private UUID ingredientId;
    private int quantity;
    private String unit;

    public CreateRecipeIngredientRequest() {
    }

    public CreateRecipeIngredientRequest(UUID ingredientId, int quantity, String unit) {
        this.ingredientId = ingredientId;
        this.quantity = quantity;
        this.unit = unit;
    }

    public UUID getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(UUID ingredientId) {
        this.ingredientId = ingredientId;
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
