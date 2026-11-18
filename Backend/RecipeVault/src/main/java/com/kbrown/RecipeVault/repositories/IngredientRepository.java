package com.kbrown.RecipeVault.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import com.kbrown.RecipeVault.domain.entities.Ingredient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository 
public interface IngredientRepository extends JpaRepository<Ingredient, UUID> {
    Optional<Ingredient> findById(UUID ingredientId);
    Page<Ingredient> findByNameContainingIgnoreCase(String query, Pageable pageable);
    Optional<Ingredient> findByNameIgnoreCase(String name);
}
