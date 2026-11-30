package com.kbrown.RecipeVault.domain.dtos.ingredientDtos;

import java.util.UUID;

public class CreateIngredientRequestDto {
    private String name;


    public CreateIngredientRequestDto() {
    }

    public CreateIngredientRequestDto(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
