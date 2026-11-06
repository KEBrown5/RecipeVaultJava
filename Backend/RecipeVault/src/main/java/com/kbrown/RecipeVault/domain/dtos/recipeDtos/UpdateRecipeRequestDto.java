package com.kbrown.RecipeVault.domain.dtos.recipeDtos;

import java.util.UUID;

import org.hibernate.validator.constraints.Length;

import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class UpdateRecipeRequestDto {
    
    @NotNull 
    private UUID id;

    @NotBlank(message = "Recipe needs a title")
    @Length(max = 50, message = "Title cannot exceed 50 characters") 
    private String title;

    @Length(max = 250, message = "Description cannot exceed 250 characters")
    private String description;

    @Positive 
    private int servings;

    @Positive
    private int prepTime;

    @Positive
    private int cooktime;

    private String imageUrl;

    @NotNull(message = "Recipe status cannot be null")
    private DraftStatusEnum status;

    @NotNull(message = "Recipe publicity cannot be null")
    private PublicityStatusEnum publicity;
}
