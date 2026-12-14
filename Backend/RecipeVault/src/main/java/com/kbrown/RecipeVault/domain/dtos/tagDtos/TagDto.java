package com.kbrown.RecipeVault.domain.dtos.tagDtos;

import java.util.UUID;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;

public class TagDto {
    private UUID id;

    @NotBlank(message = "Tag name cannot be blank")
    @Length(max = 100, message = "Tag name cannot exceed 100 characters")
    private String name;

    public TagDto() {
        
    }

    public TagDto(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}
