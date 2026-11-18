package com.kbrown.RecipeVault.domain.dtos.recipeIngredientDtos;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;

public class CreateRecipeIngredientRequestDto {
    private String name;
    private int quantity;
    private String unit;

    public CreateRecipeIngredientRequestDto() {
    }

    public CreateRecipeIngredientRequestDto(String name, int quantity, String unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    } 
}
