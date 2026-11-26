package com.kbrown.RecipeVault.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Set;
import java.util.UUID;

import com.kbrown.RecipeVault.domain.CreateTagRequest;
import com.kbrown.RecipeVault.domain.dtos.tagDtos.TagDto;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;

public interface TagService {
    Tag createTagForUser(UUID userId, CreateTagRequest request);

    Page<Tag> getTagsForUser(UUID userId, Pageable pageable);

    // Returns the owner's tags matching the given names, creating any that don't exist yet
    Set<Tag> findOrCreateTags(UUID userId, Set<String> names);
}
