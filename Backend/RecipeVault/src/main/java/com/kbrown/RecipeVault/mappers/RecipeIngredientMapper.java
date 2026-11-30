package com.kbrown.RecipeVault.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.dtos.recipeIngredientDtos.RecipeIngredientDto;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;

@Mapper (componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RecipeIngredientMapper {
    CreateRecipeIngredientRequest fromRecipeIngredientDto(RecipeIngredientDto dto);

    // The name lives on the linked Ingredient entity, not on RecipeIngredient itself
    @Mapping(source = "ingredient.name", target = "name")
    RecipeIngredientDto toRecipeIngredientDto(RecipeIngredient recipeIngredient);
}
