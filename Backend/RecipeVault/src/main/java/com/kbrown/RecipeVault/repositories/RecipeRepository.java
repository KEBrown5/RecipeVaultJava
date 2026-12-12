package com.kbrown.RecipeVault.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.Tag;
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

    // The '%' is string literal char
    // Query is wrapped with CONCAT to make it fit with the LOWER function
    // Casting it as string ensures that when query is null, Postgres knows what
    // to treat the value as instead of assuming (such as bytea)

    // Main search query for private recipes (Drafts and Published) for a user 
    @Query("SELECT DISTINCT r FROM Recipe r LEFT JOIN r.tags t " + 
        "WHERE r.publisher.id = :userId AND r.status = :status " + 
        "AND (:tagId IS NULL or t.id = :tagId) " + 
        "AND (:query IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', CAST(:query AS String), '%')) " +
        "OR LOWER(r.description) LIKE LOWER(CONCAT('%', CAST(:query AS String), '%')))"
    )
    Page<Recipe> findByPublisherIdAndStatusAndTagsIdAndQuery(@Param("userId") UUID userId, @Param("status") DraftStatusEnum status, @Param("tagId") UUID tagId, @Param("query") String query, Pageable pageable);

    // Main search query for public recipes - Basically the same as the function for private recipes, but does not require a userId
    @Query("SELECT DISTINCT r FROM Recipe r LEFT JOIN r.tags t " + 
        "WHERE r.status = :status AND r.publicity = :publicity " + 
        "AND (:tagId IS NULL OR t.id = :tagId) " +
        "AND (:query IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', CAST(:query AS String), '%')) OR LOWER(r.description) LIKE LOWER(CONCAT('%', CAST(:query AS String), '%')))"
    )
    Page<Recipe> findByStatusAndPublicityAndTagsIdAndQuery(@Param("status") DraftStatusEnum status, @Param("publicity") PublicityStatusEnum publicity, @Param("tagId") UUID tagId, @Param("query") String query, Pageable pageable);

    List<Recipe> findByTagsId(UUID tagId);
}
