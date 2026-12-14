package com.kbrown.RecipeVault;

import static com.kbrown.RecipeVault.domain.entities.DraftStatusEnum.PUBLISHED;
import static com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum.PUBLIC;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.kbrown.RecipeVault.domain.CreateIngredientRequest;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.IngredientNotFoundException;
import com.kbrown.RecipeVault.services.IngredientService;
import com.kbrown.RecipeVault.services.RecipeIngredientService;

class IngredientServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired IngredientService ingredientService;
    @Autowired RecipeIngredientService recipeIngredientService;

    private Ingredient create(String name) {
        return ingredientService.createIngredient(new CreateIngredientRequest(null, name));
    }

    // ---------------------------------------------------------------- createIngredient

    @Test
    void createIngredient_persistsIngredient() {
        Ingredient created = create("Paprika");
        flushAndClear();

        Ingredient fetched = ingredientRepository.findById(created.getId()).orElseThrow();
        assertNotNull(fetched.getId());
        assertEquals("paprika", fetched.getName()); // names are stored lowercase
    }

    // ---------------------------------------------------------------- list / search

    @Test
    void listIngredients_isPaged() {
        create("A");
        create("B");
        create("C");
        flushAndClear();

        Page<Ingredient> page = ingredientService.listIngredients(PageRequest.of(0, 2));
        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    @Test
    void searchIngredients_matchesSubstringIgnoringCase() {
        create("Brown Sugar");
        create("Powdered sugar");
        create("Salt");
        flushAndClear();

        Set<String> names = ingredientService.searchIngredients("SUGAR", PageRequest.of(0, 10)).stream()
            .map(Ingredient::getName).collect(Collectors.toSet());
        assertEquals(Set.of("brown sugar", "powdered sugar"), names);
    }

    @Test
    void searchIngredients_noMatches_returnsEmptyPage() {
        create("Salt");
        flushAndClear();

        assertTrue(ingredientService.searchIngredients("saffron", PageRequest.of(0, 10)).isEmpty());
    }

    // ---------------------------------------------------------------- findOrCreate

    @Test
    void findOrCreate_createsNewIngredientWithCleanedName() {
        Ingredient ingredient = ingredientService.findOrCreate("   Olive    Oil  ");
        flushAndClear();

        assertEquals("olive oil", ingredientRepository.findById(ingredient.getId()).orElseThrow().getName());
    }

    @Test
    void findOrCreate_returnsExistingIngredientIgnoringCaseAndWhitespace() {
        Ingredient existing = create("Olive Oil");
        flushAndClear();
        long before = ingredientRepository.count();

        Ingredient found = ingredientService.findOrCreate("  olive   OIL ");

        assertEquals(existing.getId(), found.getId());
        assertEquals(before, ingredientRepository.count());
    }

    // ---------------------------------------------------------------- deleteIngredient

    @Test
    void deleteIngredient_removesIngredient() {
        Ingredient ingredient = create("Temporary");
        flushAndClear();

        ingredientService.deleteIngredient(ingredient.getId());
        flushAndClear();

        assertTrue(ingredientRepository.findById(ingredient.getId()).isEmpty());
    }

    @Test
    void deleteIngredient_unknownId_throwsIngredientNotFound() {
        assertThrows(IngredientNotFoundException.class, () -> ingredientService.deleteIngredient(UUID.randomUUID()));
    }

    @Test
    void deleteIngredient_usedByRecipe_removesItFromRecipeButKeepsRecipe() {
        User user = persistUser("owner", "owner@example.com");
        Recipe recipe = createRecipe(user, "Uses sugar", PUBLISHED, PUBLIC); // Flour + Sugar
        flushAndClear();
        Ingredient sugar = ingredientRepository.findByNameIgnoreCase("Sugar").orElseThrow();

        ingredientService.deleteIngredient(sugar.getId());
        flushAndClear();

        assertTrue(recipeRepository.findById(recipe.getId()).isPresent());
        List<String> remaining = recipeIngredientRepository.findByIdRecipeId(recipe.getId()).stream()
            .map(ri -> ri.getIngredient().getName()).toList();
        assertEquals(List.of("flour"), remaining);
    }

    // ---------------------------------------------------------------- RecipeIngredientService

    @Test
    void recipeIngredientService_getIngredients_returnsOnlyThatRecipesIngredients() {
        User user = persistUser("owner", "owner@example.com");
        Recipe first = createRecipe(user, "First", PUBLISHED, PUBLIC);   // Flour + Sugar
        Recipe second = createRecipe(user, "Second", PUBLISHED, PUBLIC); // Flour + Sugar
        flushAndClear();

        List<RecipeIngredient> ingredients = recipeIngredientService.getIngredients(first.getId());

        assertEquals(2, ingredients.size());
        assertTrue(ingredients.stream().allMatch(ri -> ri.getRecipe().getId().equals(first.getId())));
        assertEquals(Set.of("flour", "sugar"),
            ingredients.stream().map(ri -> ri.getIngredient().getName()).collect(Collectors.toSet()));
        // Both recipes share the same ingredient rows
        assertEquals(2, recipeIngredientService.getIngredients(second.getId()).size());
    }

    @Test
    void recipeIngredientService_getIngredients_unknownRecipe_returnsEmptyList() {
        assertTrue(recipeIngredientService.getIngredients(UUID.randomUUID()).isEmpty());
    }
}
