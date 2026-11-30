package com.kbrown.RecipeVault.domain;

import java.util.UUID;

public class CreateIngredientRequest {
    private UUID id;
    private String name;

    public CreateIngredientRequest() {
    }

    public CreateIngredientRequest(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
