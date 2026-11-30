package com.kbrown.RecipeVault.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.kbrown.RecipeVault.domain.CreateStepRequest;
import com.kbrown.RecipeVault.domain.dtos.recipeDtos.StepDto;
import com.kbrown.RecipeVault.domain.entities.Step;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StepMapper {
    CreateStepRequest fromStepDto(StepDto dto);

    StepDto toDto(Step step);
}
