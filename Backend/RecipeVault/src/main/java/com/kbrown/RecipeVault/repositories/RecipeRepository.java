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
import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, UUID> {
    Optional<Recipe> findByPublisherIdAndId(UUID userId, UUID recipeId);

    Optional<Recipe> findByIdAndStatus(UUID recipeId, DraftStatusEnum status);

    Optional<Recipe> findByIdAndStatusAndPublicity(UUID recipeId, DraftStatusEnum status, PublicityStatusEnum publicity);

    Page<Recipe> findByPublisherId(UUID userId, Pageable pageable);

    Page<Recipe> findByStatus(DraftStatusEnum status, Pageable pageable);

    Page<Recipe> findByStatusAndPublicity(DraftStatusEnum status, PublicityStatusEnum publicity, Pageable pageable);

    // Public page for a logged-in user: everyone's published public recipes except their own
    Page<Recipe> findByStatusAndPublicityAndPublisherIdNot(DraftStatusEnum status, PublicityStatusEnum publicity,
            UUID userId, Pageable pageable);

    Page<Recipe> findByStatusAndPublisherId(DraftStatusEnum status, UUID userId, Pageable pageable);

    // Same as above, but only recipes that have the given tag ("TagsId" = a tag in recipe.tags with this id)
    Page<Recipe> findByStatusAndPublisherIdAndTagsId(DraftStatusEnum status, UUID userId, UUID tagId, Pageable pageable);

    // Used to check image access without loading the recipe
    boolean existsByImageUrlAndPublisherId(String imageUrl, UUID userId);

    boolean existsByImageUrlAndStatusAndPublicity(String imageUrl, DraftStatusEnum status, PublicityStatusEnum publicity);

}
