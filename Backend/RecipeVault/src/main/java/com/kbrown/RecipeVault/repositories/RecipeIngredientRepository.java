package com.kbrown.RecipeVault.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredientId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository 
public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, RecipeIngredientId> {
    List<RecipeIngredient> findByIdRecipeId(UUID recipeId);
    Optional<RecipeIngredient> findById(UUID recipeIngredientId);
}
