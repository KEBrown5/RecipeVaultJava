package com.kbrown.RecipeVault.domain.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;

// TODO - Update this entity to have a name field, make description optional to accomodate it
@Entity 
@Table (name = "steps")
public class Step {
    public Step() {

    }

    public Step(UUID id, @Positive int stepNumber, String description, String name, Recipe recipe) {
        this.id = id;
        this.stepNumber = stepNumber;
        this.description = description;
        this.name = name;
        this.recipe = recipe;
    }

    @Id 
    @Column(name = "id", updatable = false, nullable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Positive 
    @Column(name = "stepNumber", nullable = false)
    private int stepNumber;

    @Column(name = "description", nullable = false)
    private String description;

    // A join column is used here to create a foreign key that 
    // references the other side
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipeId", nullable = false, updatable = false)
    private Recipe recipe;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(int stepNumber) {
        this.stepNumber = stepNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
