package com.kbrown.RecipeVault.domain;

import java.util.UUID;

public class AddStepRequest {
    private String description;

    public AddStepRequest() {
    }

    public AddStepRequest(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
