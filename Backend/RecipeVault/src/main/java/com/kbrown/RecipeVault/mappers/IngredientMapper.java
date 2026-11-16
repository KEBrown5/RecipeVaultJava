package com.kbrown.RecipeVault.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.kbrown.RecipeVault.domain.CreateIngredientRequest;
import com.kbrown.RecipeVault.domain.dtos.ingredientDtos.CreateIngredientRequestDto;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IngredientMapper {
    CreateIngredientRequest fromCreateIngredientRequestDto(CreateIngredientRequestDto dto);

    
}
