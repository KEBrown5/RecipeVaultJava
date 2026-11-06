package com.kbrown.RecipeVault.domain.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity 
@Table(name = "ingredeints")
public class Ingredient {
    public Ingredient() {

    }

    public Ingredient(UUID id, String name, String notes, List<RecipeIngredient> recipeIngredients) {
        this.id = id;
        this.name = name;
        this.notes = notes;
        this.recipeIngredients = recipeIngredients;
    }

    @Id 
    @Column(name = "id", nullable = false, updatable = false) 
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    // This would give users the chance to add additional qualifiers
    // to their ingredient, such as "diced" or "smoked"
    @Column(name = "notes")
    private String notes;

    @OneToMany(mappedBy = "ingredientId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeIngredient> recipeIngredients = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<RecipeIngredient> getRecipeIngredients() {
        return recipeIngredients;
    }

    public void setRecipeIngredients(List<RecipeIngredient> recipeIngredients) {
        this.recipeIngredients = recipeIngredients;
    } 
}
