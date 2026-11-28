package com.kbrown.RecipeVault.services.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.kbrown.RecipeVault.domain.CreateTagRequest;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.TagException;
import com.kbrown.RecipeVault.exceptions.UserNotFoundException;
import com.kbrown.RecipeVault.repositories.TagRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.TagService;
import com.kbrown.RecipeVault.services.UserService;

import jakarta.transaction.Transactional;

@Service 
public class TagServiceImpl implements TagService {
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public TagServiceImpl(TagRepository tagRepository, UserRepository userRepository, UserService userService) {
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
        this.userService = userService;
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
    @Transactional
    public Set<Tag> findOrCreateTags(UUID userId, Set<String> names) {
        if (names == null || names.isEmpty()) {
            return new HashSet<>();
        }

        Set<String> normalizedNames = names.stream()
            .map(this::normalizeName)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        if (normalizedNames.isEmpty()) {
            return new HashSet<>();
        }

        Set<Tag> tags = new HashSet<>(tagRepository.findByOwnerIdAndNameIn(userId, normalizedNames));

        Set<String> existingNames = tags.stream()
            .map(Tag::getName)
            .collect(Collectors.toSet());

        List<Tag> newTags = normalizedNames.stream()
            .filter(name -> !existingNames.contains(name))
            .map(name -> new Tag(null, name, userService.getUserById(userId)))
            .toList();

        tags.addAll(tagRepository.saveAll(newTags));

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
