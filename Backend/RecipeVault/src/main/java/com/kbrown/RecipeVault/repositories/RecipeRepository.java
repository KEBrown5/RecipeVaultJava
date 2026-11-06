package com.kbrown.RecipeVault.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;

@Repository 
public interface RecipeRepository extends JpaRepository<Recipe, UUID> {
    Optional<Recipe> findByPublisherIdAndId(UUID userId, UUID recipeId);

    Optional<Recipe> findByIdAndStatus(UUID recipeId, DraftStatusEnum status);

    Page<Recipe> findByPublisherId(UUID userId, Pageable pageable);

    Page<Recipe> findByStatus(DraftStatusEnum status, Pageable pageable);

    Page<Recipe> findByStatusAndPublisherId(DraftStatusEnum status, UUID userId, Pageable pageable);

    

    // TODO - update this search function
    // Page<Recipe> searchRecipes(String query, Pageable pageable);
}
