package com.kbrown.RecipeVault.domain.dtos.recipeIngredientDtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class RecipeIngredientDto {
    @NotBlank(message = "Ingredient name cannot be blank")
    private String name;

    @Positive(message = "Quantity must be greater than 0")
    private double quantity;

    @NotBlank(message = "Unit cannot be blank")
    private String unit;

    public RecipeIngredientDto() {
    }

    public RecipeIngredientDto(@NotBlank(message = "Ingredient name cannot be blank") String name,
            @Positive(message = "Quantity must be greater than 0") double quantity,
            @NotBlank(message = "Unit cannot be blank") String unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    } 
}
