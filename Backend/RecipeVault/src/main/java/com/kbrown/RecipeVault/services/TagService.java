package com.kbrown.RecipeVault.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Set;
import java.util.UUID;

import com.kbrown.RecipeVault.domain.CreateTagRequest;
import com.kbrown.RecipeVault.domain.UpdateTagRequest;
import com.kbrown.RecipeVault.domain.dtos.tagDtos.TagDto;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;

public interface TagService {
    Tag createTagForUser(UUID userId, CreateTagRequest request);

    Page<Tag> getTagsForUser(UUID userId, Pageable pageable);

    Tag updateTagForUser(UUID userId, UUID id, UpdateTagRequest request);

    void deleteTagForUser(UUID userId, UUID id);

    // Returns the given tags, all of which must belong to the user.
    // Throws TagNotFoundException if any ID is unknown or owned by someone else
    Set<Tag> getTagsForUserByIds(UUID userId, Set<UUID> tagIds);
}
