package com.kbrown.RecipeVault.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import com.kbrown.RecipeVault.domain.entities.Tag;

@Repository 
public interface TagRepository extends JpaRepository<Tag, UUID> {
    Optional<Tag> findByNameAndOwnerId(String name, UUID userId);

    Page<Tag> findByOwnerId(UUID userId, Pageable pageable);

    List<Tag> findByOwnerIdAndNameIn(UUID userId, Collection<String> names);
}
