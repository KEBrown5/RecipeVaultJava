package com.kbrown.RecipeVault.domain.dtos.recipeDtos;

import jakarta.validation.constraints.NotBlank;

public class StepDto {
    @NotBlank(message = "Step name cannot be blank")
    private String name;

    @NotBlank(message = "Step description cannot be blank")
    private String description;

    public StepDto() {

    }

    public StepDto(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
