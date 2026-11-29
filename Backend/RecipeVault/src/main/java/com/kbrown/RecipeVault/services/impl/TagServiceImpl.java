package com.kbrown.RecipeVault.services.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.kbrown.RecipeVault.domain.CreateTagRequest;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.TagException;
import com.kbrown.RecipeVault.exceptions.TagNotFoundException;
import com.kbrown.RecipeVault.exceptions.UserNotFoundException;
import com.kbrown.RecipeVault.repositories.TagRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.TagService;

@Service 
public class TagServiceImpl implements TagService {
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    public TagServiceImpl(TagRepository tagRepository, UserRepository userRepository) {
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
    }

    @Override 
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
    public Page<Tag> getTagsForUser(UUID userId, Pageable pageable) {
        return tagRepository.findByOwnerId(userId, pageable);
    }

    @Override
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
