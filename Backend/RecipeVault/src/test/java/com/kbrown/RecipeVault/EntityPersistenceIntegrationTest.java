package com.kbrown.RecipeVault;

import static com.kbrown.RecipeVault.domain.entities.DraftStatusEnum.PUBLISHED;
import static com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum.PUBLIC;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredientId;
import com.kbrown.RecipeVault.domain.entities.Step;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;

import jakarta.validation.ConstraintViolationException;

/**
 * Tests the entity mappings themselves (constraints, auditing, cascades, ordering, keys)
 * by going straight through the repositories rather than the services.
 */
class EntityPersistenceIntegrationTest extends AbstractIntegrationTest {

    // ---------------------------------------------------------------- User

    @Test
    void user_auditTimestampsAreSetOnCreateAndUpdate() {
        User user = persistUser("alice", "alice@example.com");
        flushAndClear();

        User fetched = userRepository.findById(user.getId()).orElseThrow();
        LocalDateTime createdAt = fetched.getCreatedAt();
        LocalDateTime firstUpdatedAt = fetched.getUpdatedAt();
        assertNotNull(createdAt);
        assertNotNull(firstUpdatedAt);

        fetched.setUsername("alice2");
        userRepository.saveAndFlush(fetched);
        em.clear();

        User updated = userRepository.findById(user.getId()).orElseThrow();
        assertEquals(createdAt, updated.getCreatedAt(), "createdAt must never change");
        assertFalse(updated.getUpdatedAt().isBefore(firstUpdatedAt));
    }

    @Test
    void user_emailMustBeUnique() {
        persistUser("alice", "same@example.com");
        flushAndClear();

        User duplicate = new User();
        duplicate.setUsername("impostor");
        duplicate.setEmail("same@example.com");
        duplicate.setPassword("pw");

        assertThrows(DataIntegrityViolationException.class, () -> userRepository.saveAndFlush(duplicate));
    }

    @Test
    void user_invalidEmailIsRejectedByValidation() {
        User user = new User();
        user.setUsername("bad");
        user.setEmail("not-an-email");
        user.setPassword("pw");

        assertThrows(ConstraintViolationException.class, () -> {
            em.persist(user);
            em.flush();
        });
    }

    @Test
    void user_findByEmail() {
        User user = persistUser("alice", "alice@example.com");
        flushAndClear();

        assertEquals(user.getId(), userRepository.findByEmail("alice@example.com").orElseThrow().getId());
        assertTrue(userRepository.findByEmail("missing@example.com").isEmpty());
    }

    // ---------------------------------------------------------------- Tag

    @Test
    void tag_nameMustBeUniquePerOwner() {
        User user = persistUser("alice", "alice@example.com");
        tagRepository.saveAndFlush(new Tag(null, "dup", user));

        assertThrows(DataIntegrityViolationException.class,
            () -> tagRepository.saveAndFlush(new Tag(null, "dup", user)));
    }

    @Test
    void tag_findByNameAndOwnerId() {
        User alice = persistUser("alice", "alice@example.com");
        User bob = persistUser("bob", "bob@example.com");
        Tag tag = tagRepository.save(new Tag(null, "vegan", alice));
        flushAndClear();

        assertEquals(tag.getId(), tagRepository.findByNameAndOwnerId("vegan", alice.getId()).orElseThrow().getId());
        assertTrue(tagRepository.findByNameAndOwnerId("vegan", bob.getId()).isEmpty());
    }

    // ---------------------------------------------------------------- Step

    @Test
    void steps_areLoadedInStepNumberOrder() {
        User user = persistUser("alice", "alice@example.com");
        Recipe recipe = newRecipe(user, "Ordered");
        // Added out of order on purpose
        recipe.getSteps().add(new Step(null, 3, "third", "Three", recipe));
        recipe.getSteps().add(new Step(null, 1, "first", "One", recipe));
        recipe.getSteps().add(new Step(null, 2, "second", "Two", recipe));
        recipeRepository.save(recipe);
        flushAndClear();

        List<Integer> order = recipeRepository.findById(recipe.getId()).orElseThrow()
            .getSteps().stream().map(Step::getStepNumber).toList();
        assertEquals(List.of(1, 2, 3), order);
    }

    @Test
    void steps_removedFromRecipeAreDeleted() {
        User user = persistUser("alice", "alice@example.com");
        Recipe recipe = createRecipe(user, "Two steps", PUBLISHED, PUBLIC);
        flushAndClear();

        Recipe fetched = recipeRepository.findById(recipe.getId()).orElseThrow();
        Step removed = fetched.getSteps().remove(0);
        recipeRepository.saveAndFlush(fetched);
        em.clear();

        assertTrue(stepRepository.findById(removed.getId()).isEmpty());
        assertEquals(1, recipeRepository.findById(recipe.getId()).orElseThrow().getSteps().size());
    }

    @Test
    void step_withoutRecipe_isRejected() {
        Step step = new Step(null, 1, "desc", "name", null);

        assertThrows(DataIntegrityViolationException.class, () -> stepRepository.saveAndFlush(step));
    }

    // ---------------------------------------------------------------- RecipeIngredient

    @Test
    void recipeIngredient_compositeKeyIsFilledFromRecipeAndIngredient() {
        User user = persistUser("alice", "alice@example.com");
        Ingredient salt = ingredientRepository.save(new Ingredient(null, "Salt", null));
        Recipe recipe = newRecipe(user, "Salty");
        RecipeIngredient ri = new RecipeIngredient(recipe, salt);
        ri.setQuantity(1.5);
        ri.setUnit("tsp");
        recipe.getRecipeIngredients().add(ri);
        recipeRepository.save(recipe);
        flushAndClear();

        RecipeIngredientId expectedId = new RecipeIngredientId(salt.getId(), recipe.getId());
        RecipeIngredient fetched = recipeIngredientRepository.findById(expectedId).orElseThrow();
        assertEquals(1.5, fetched.getQuantity());
        assertEquals("tsp", fetched.getUnit());
        assertEquals(recipe.getId(), fetched.getRecipe().getId());
        assertEquals(salt.getId(), fetched.getIngredient().getId());
    }

    @Test
    void ingredient_findByNameIgnoreCaseAndContaining() {
        ingredientRepository.save(new Ingredient(null, "Brown Sugar", null));
        flushAndClear();

        assertTrue(ingredientRepository.findByNameIgnoreCase("brown sugar").isPresent());
        assertTrue(ingredientRepository.findByNameIgnoreCase("sugar").isEmpty());
        assertEquals(1, ingredientRepository.findByNameContainingIgnoreCase("SUG",
            org.springframework.data.domain.PageRequest.of(0, 10)).getTotalElements());
    }

    // ---------------------------------------------------------------- Recipe

    @Test
    void recipe_tagsArePersistedThroughJoinTable() {
        User user = persistUser("alice", "alice@example.com");
        Tag tag = tagRepository.save(new Tag(null, "quick", user));
        Recipe recipe = newRecipe(user, "Tagged");
        recipe.getTags().add(tag);
        recipeRepository.save(recipe);
        flushAndClear();

        Recipe fetched = recipeRepository.findById(recipe.getId()).orElseThrow();
        assertEquals(1, fetched.getTags().size());
        assertEquals("quick", fetched.getTags().iterator().next().getName());
        assertEquals(user.getId(), fetched.getPublisher().getId());
    }

    @Test
    void recipe_titleIsRequired() {
        User user = persistUser("alice", "alice@example.com");
        Recipe recipe = newRecipe(user, null);

        assertThrows(DataIntegrityViolationException.class, () -> recipeRepository.saveAndFlush(recipe));
    }

    // A minimal valid recipe, built without the service
    private static Recipe newRecipe(User publisher, String title) {
        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setServings(1);
        recipe.setPrepTime(1);
        recipe.setCookTime(1);
        recipe.setStatus(PUBLISHED);
        recipe.setPublicity(PUBLIC);
        recipe.setPublisher(publisher);
        return recipe;
    }
}
