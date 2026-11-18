package com.kbrown.RecipeVault.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.dtos.recipeIngredientDtos.CreateRecipeIngredientRequestDto;

@Mapper (componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RecipeIngredientMapper {
    CreateRecipeIngredientRequest fromAddRecipeIngredientRequest(CreateRecipeIngredientRequestDto dto);
}
