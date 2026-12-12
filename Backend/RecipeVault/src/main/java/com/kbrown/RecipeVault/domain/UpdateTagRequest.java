package com.kbrown.RecipeVault.domain;

import java.util.UUID;

public class UpdateTagRequest {
    private UUID id;
    private String name;

    public UpdateTagRequest() {
        
    }

    public UpdateTagRequest(UUID id, String name) {
        this.name = name;
        this.id = id;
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
