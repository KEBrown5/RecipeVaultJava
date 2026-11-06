package com.kbrown.RecipeVault.domain.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;

@Entity 
@Table (name = "recipes")
public class Recipe {

    public Recipe() {

    }

    public Recipe(UUID id, String title, String description, @Positive int servings, @Positive int prepTime,
            @Positive int cookTime, String imageUrl, LocalDateTime createdAt, LocalDateTime updatedAt,
            DraftStatusEnum status, PublicityStatusEnum publicity, User publisher) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.servings = servings;
        this.prepTime = prepTime;
        this.cookTime = cookTime;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.status = status;
        this.publicity = publicity;
        this.publisher = publisher;
    }

    @Id 
    @Column(name = "id", updatable = false, nullable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description")
    private String description;

    @Positive 
    @Column(name = "servings")
    private int servings;

    @Positive 
    @Column(name = "prepTime")
    private int prepTime;

    @Positive 
    @Column(name = "cookTime")
    private int cookTime;

    @Column(name = "imageUrl")
    private String imageUrl;

    @CreatedDate
    @Column(name = "createdAt", updatable = false, nullable = false) 
    private LocalDateTime createdAt;

    @LastModifiedDate 
    @Column(name = "updatedAt", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DraftStatusEnum status;

    // TODO - Implement status checking (A post cannot be in draft state
    // but public at the same time)

    @Column(name = "viewable", nullable = false)
    @Enumerated(EnumType.STRING)
    private PublicityStatusEnum publicity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId")
    private User publisher;

    // OneToMany is used here to reference the steps associated with this recipe.
    // We don't need a column for it, as the InstructionStep table already holds
    // a foreign key column that we can reference with the recipe ID
    @OneToMany(mappedBy = "stepNumberId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InstructionStep> instructionSteps = new ArrayList<>();

    // Many to many relationship to ingredients, done through this join table
    @OneToMany(mappedBy = "recipeId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeIngredient> recipeIngredients = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "recipeTags",
        joinColumns = @JoinColumn(name = "recipeId"),
        inverseJoinColumns = @JoinColumn(name="tagId")
    )
    private Set<Tag> tags = new HashSet<>();

    // Helper functions to manage ingredients associated with the recipe
    // public void addIngredient(Ingredient ingredient) {
    //     // Get a reference to the join table
    //     RecipeIngredient recipeIngredient = new RecipeIngredient(this, ingredient);

    //     // Add this reference to this recipe's list of recipeIngredients
    //     recipeIngredients.add(recipeIngredient);

    //     // Add it to the ingredient table's list as well
    //     ingredient.getRecipeIngredients().add(recipeIngredient);
    // }

    // public void removeIngredient(Ingredient ingredient) {
    //     // For every recipeIngredient in our list, remove any that contain
    //     // the given ingredient
    //     recipeIngredients.removeIf(r -> {
    //         if (r.getIngredient().equals(ingredient)) {
    //             ingredient.getRecipeIngredients().remove(r);
    //         }
    //         return false;
    //     });
    // }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public int getPrepTime() {
        return prepTime;
    }

    public void setPrepTime(int prepTime) {
        this.prepTime = prepTime;
    }

    public int getCookTime() {
        return cookTime;
    }

    public void setCookTime(int cookTime) {
        this.cookTime = cookTime;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public DraftStatusEnum getStatus() {
        return status;
    }

    public void setStatus(DraftStatusEnum status) {
        this.status = status;
    }

    public User getPublisher() {
        return publisher;
    }

    public void setPublisher(User publisher) {
        this.publisher = publisher;
    }

    public PublicityStatusEnum getPublicity() {
        return publicity;
    }

    public void setPublicity(PublicityStatusEnum publicity) {
        this.publicity = publicity;
    }
    
}
