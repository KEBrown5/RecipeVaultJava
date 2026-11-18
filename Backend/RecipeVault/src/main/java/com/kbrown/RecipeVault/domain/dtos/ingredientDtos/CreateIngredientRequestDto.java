package com.kbrown.RecipeVault.domain.dtos.ingredientDtos;

import java.util.UUID;

public class CreateIngredientRequestDto {
    private String name;
    private String notes;

    
    public CreateIngredientRequestDto() {
    }
    
    public CreateIngredientRequestDto(String name, String notes) {
        this.name = name;
        this.notes = notes;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }  
}
