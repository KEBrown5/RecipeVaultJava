package com.kbrown.RecipeVault.domain.entities;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

// Composite key for the many to many join table between
// recipe and ingredient

@Embeddable 
public class RecipeIngredientId implements Serializable{

    public RecipeIngredientId() {

    }

    public RecipeIngredientId(UUID ingredientId, UUID recipeId) {
        this.ingredientId = ingredientId;
        this.recipeId = recipeId;
    }

    @Column(name = "ingredientId")
    private UUID ingredientId;

    @Column(name = "recipeId")
    private UUID recipeId;

    public UUID getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(UUID ingredientId) {
        this.ingredientId = ingredientId;
    }

    public UUID getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(UUID recipeId) {
        this.recipeId = recipeId;
    }

    @Override 
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass())
            return false;

        RecipeIngredientId that = (RecipeIngredientId) o;
        return Objects.equals(ingredientId, that.ingredientId) &&
            Objects.equals(recipeId, that.recipeId);
    }

    @Override 
    public int hashCode() {
        return Objects.hash(ingredientId, recipeId);
    }
}
