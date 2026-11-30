package com.kbrown.RecipeVault.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.kbrown.RecipeVault.domain.CreateRecipeRequest;
import com.kbrown.RecipeVault.domain.UpdateRecipeRequest;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.CreateRecipeRequestDto;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.CreateRecipeResponseDto;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.RecipeDto;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.UpdateRecipeRequestDto;
import com.kbrown.RecipeVault.domain.entities.Recipe;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = { RecipeIngredientMapper.class })
public interface RecipeMapper {
    
    // Custom mapping here makes it ignore the recipeIngredientDtos, which is needed
    // in order to get the name field from it
    CreateRecipeRequest fromCreateRecipeRequestDto(CreateRecipeRequestDto dto);

    CreateRecipeResponseDto toCreateRecipeResponseDto(Recipe recipe);

    RecipeDto toRecipeDto(Recipe recipe);

    UpdateRecipeRequest fromUpdateRecipeRequestDto(UpdateRecipeRequestDto dto);
}
