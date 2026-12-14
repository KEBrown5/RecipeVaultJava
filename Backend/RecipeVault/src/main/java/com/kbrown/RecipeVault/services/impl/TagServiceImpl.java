package com.kbrown.RecipeVault.services.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kbrown.RecipeVault.domain.CreateTagRequest;
import com.kbrown.RecipeVault.domain.UpdateTagRequest;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.TagException;
import com.kbrown.RecipeVault.exceptions.TagNotFoundException;
import com.kbrown.RecipeVault.exceptions.UserNotFoundException;
import com.kbrown.RecipeVault.repositories.RecipeRepository;
import com.kbrown.RecipeVault.repositories.TagRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.TagService;

@Service 
public class TagServiceImpl implements TagService {
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;

    public TagServiceImpl(TagRepository tagRepository, UserRepository userRepository, RecipeRepository recipeRepository) {
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
        this.recipeRepository = recipeRepository;
    }

    @Override 
    @Transactional
    public Tag createTagForUser(UUID userId, CreateTagRequest request) {
        String name = normalizeName(request.getName());

        if (name == null) {
            throw new TagException("Tag name cannot be blank");
        }

        if (tagRepository.findByNameAndOwnerId(name, userId).isPresent()) {
            throw new TagException("Tag already exists");
        }

        User owner = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(String.format("User with ID '%s' not found", userId)));

        Tag tag = new Tag();
        tag.setName(name);
        tag.setOwner(owner);

        return tagRepository.save(tag);
    }

    @Override
    @Transactional
    public Tag updateTagForUser(UUID userId, UUID id, UpdateTagRequest request) {
        String name = normalizeName(request.getName());

        // Make sure tag name is not null
        if (name == null) {
            throw new TagException("Tag name cannot be blank");
        }

        // Check that the tag to be updated exists
        Tag existingTag = tagRepository.findByOwnerIdAndId(userId, id).orElseThrow(() -> new TagNotFoundException("Tag not found"));

        // Make sure the new tag name doesn't already exist
        Optional<Tag> sameName = tagRepository.findByNameAndOwnerId(name, userId);
        if (sameName.isPresent() && !sameName.get().getId().equals(id)) {
            throw new TagException("Tag already exists");
        }

        existingTag.setName(name);
        return tagRepository.save(existingTag);
    }

    @Override
    @Transactional
    public void deleteTagForUser(UUID userId, UUID id) {
        Tag existingTag = tagRepository.findByOwnerIdAndId(userId, id).orElseThrow(() -> new TagNotFoundException("Tag not found"));
        List<Recipe> existingRecipes = recipeRepository.findByTagsId(id);

        // Remove all mappings of the given tag before deleting it
        for (Recipe recipe : existingRecipes) {
            recipe.getTags().removeIf(tag -> tag.getId().equals(id));
        }

        tagRepository.delete(existingTag);
    }

    @Override 
    @Transactional(readOnly = true)
    public Page<Tag> getTagsForUser(UUID userId, Pageable pageable) {
        return tagRepository.findByOwnerId(userId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Tag> getTagsForUserByIds(UUID userId, Set<UUID> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }

        // Filtering by owner means another user's tag ID is treated the same as one that doesn't exist
        Set<Tag> tags = new HashSet<>(tagRepository.findByOwnerIdAndIdIn(userId, tagIds));

        if (tags.size() != tagIds.size()) {
            throw new TagNotFoundException("One or more tags were not found");
        }

        return tags;
    }

    // Normalizes a tag name so "Vegan", " vegan" and "vegan" all resolve to the same tag.
    // Returns null when the name is null or blank, so callers can decide how to handle it.
    private String normalizeName(String name) {
        if (name == null) {
            return null;
        }

        String normalized = name.trim().toLowerCase(Locale.ROOT);

        return normalized.isEmpty() ? null : normalized;
    }
}
