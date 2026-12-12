package com.kbrown.RecipeVault.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.kbrown.RecipeVault.domain.CreateTagRequest;
import com.kbrown.RecipeVault.domain.UpdateTagRequest;
import com.kbrown.RecipeVault.domain.dtos.tagDtos.TagDto;
import com.kbrown.RecipeVault.domain.entities.Tag;

@Mapper (componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TagMapper {
    TagDto toTagDto(Tag tag);

    CreateTagRequest fromTagDto(TagDto tagDto);

    UpdateTagRequest fromUpdateTagRequestDto(TagDto dto);
}
