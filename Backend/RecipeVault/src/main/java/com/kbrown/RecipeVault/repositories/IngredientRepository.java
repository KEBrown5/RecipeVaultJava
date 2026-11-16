package com.kbrown.RecipeVault.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import com.kbrown.RecipeVault.domain.entities.Ingredient;

@Repository 
public interface IngredientRepository extends JpaRepository<Ingredient, UUID> {
    Optional<Ingredient> findById(UUID ingredientId);
}
