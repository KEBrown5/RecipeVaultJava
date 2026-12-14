package com.kbrown.RecipeVault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.CreateRecipeRequest;
import com.kbrown.RecipeVault.domain.CreateStepRequest;
import com.kbrown.RecipeVault.domain.UpdateRecipeRequest;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.Step;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.RecipeNotFoundException;
import com.kbrown.RecipeVault.exceptions.TagNotFoundException;
import com.kbrown.RecipeVault.exceptions.UserNotFoundException;

import jakarta.validation.ConstraintViolationException;

import static com.kbrown.RecipeVault.domain.entities.DraftStatusEnum.DRAFT;
import static com.kbrown.RecipeVault.domain.entities.DraftStatusEnum.PUBLISHED;
import static com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum.PRIVATE;
import static com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum.PUBLIC;

class RecipeServiceIntegrationTest extends AbstractIntegrationTest {

    private static final Pageable PAGE = PageRequest.of(0, 50);

    private static Set<String> titles(Page<Recipe> page) {
        return page.stream().map(Recipe::getTitle).collect(Collectors.toSet());
    }

    private long stepCountFor(UUID recipeId) {
        return em.createQuery("select count(s) from Step s where s.recipe.id = :id", Long.class)
            .setParameter("id", recipeId)
            .getSingleResult();
    }

    // ---------------------------------------------------------------- createRecipe

    @Test
    void createRecipe_forcesDraftsToBePrivate() {
        User user = persistUser("owner", "owner@example.com");

        Recipe recipe = createRecipe(user, "Draft", DRAFT, PUBLIC);
        flushAndClear();

        Recipe fetched = recipeRepository.findById(recipe.getId()).orElseThrow();
        assertEquals(DRAFT, fetched.getStatus());
        assertEquals(PRIVATE, fetched.getPublicity());
    }

    @Test
    void createRecipe_keepsRequestedPublicityWhenPublished() {
        User user = persistUser("owner", "owner@example.com");

        Recipe privateRecipe = createRecipe(user, "Private", PUBLISHED, PRIVATE);
        Recipe publicRecipe = createRecipe(user, "Public", PUBLISHED, PUBLIC);
        flushAndClear();

        assertEquals(PRIVATE, recipeRepository.findById(privateRecipe.getId()).orElseThrow().getPublicity());
        assertEquals(PUBLIC, recipeRepository.findById(publicRecipe.getId()).orElseThrow().getPublicity());
    }

    @Test
    void createRecipe_setsAuditTimestamps() {
        User user = persistUser("owner", "owner@example.com");

        Recipe recipe = createRecipe(user, "Timestamps", PUBLISHED, PUBLIC);
        flushAndClear();

        Recipe fetched = recipeRepository.findById(recipe.getId()).orElseThrow();
        assertNotNull(fetched.getCreatedAt());
        assertNotNull(fetched.getUpdatedAt());
    }

    @Test
    void createRecipe_reusesExistingIngredientsIgnoringCaseAndWhitespace() {
        User user = persistUser("owner", "owner@example.com");
        Ingredient flour = ingredientRepository.save(new Ingredient(null, "Flour", null));
        long ingredientsBefore = ingredientRepository.count();

        CreateRecipeRequest request = recipeRequest("Reuse", PUBLISHED, PUBLIC, Set.of());
        request.setRecipeIngredients(List.of(new CreateRecipeIngredientRequest("  flOUR  ", 3, "cups")));
        Recipe recipe = recipeService.createRecipe(user.getId(), request);
        flushAndClear();

        assertEquals(ingredientsBefore, ingredientRepository.count(), "No new ingredient should be created");
        List<RecipeIngredient> saved = recipeIngredientRepository.findByIdRecipeId(recipe.getId());
        assertEquals(1, saved.size());
        assertEquals(flour.getId(), saved.get(0).getIngredient().getId());
    }

    @Test
    void createRecipe_withNoTagIds_savesRecipeWithoutTags() {
        User user = persistUser("owner", "owner@example.com");

        Recipe recipe = createRecipe(user, "No tags", PUBLISHED, PUBLIC, null, null);
        flushAndClear();

        assertTrue(recipeRepository.findById(recipe.getId()).orElseThrow().getTags().isEmpty());
    }

    @Test
    void createRecipe_unknownUser_throwsUserNotFound() {
        CreateRecipeRequest request = recipeRequest("Orphan", PUBLISHED, PUBLIC, Set.of());

        assertThrows(UserNotFoundException.class, () -> recipeService.createRecipe(UUID.randomUUID(), request));
    }

    @Test
    void createRecipe_withAnotherUsersTag_throwsTagNotFound() {
        User owner = persistUser("owner", "owner@example.com");
        User other = persistUser("other", "other@example.com");
        UUID othersTag = createTag(other, "theirs");

        CreateRecipeRequest request = recipeRequest("Stolen tag", PUBLISHED, PUBLIC, Set.of(othersTag));

        assertThrows(TagNotFoundException.class, () -> recipeService.createRecipe(owner.getId(), request));
    }

    @Test
    void createRecipe_withNonPositiveServings_isRejectedByValidation() {
        User user = persistUser("owner", "owner@example.com");
        CreateRecipeRequest request = recipeRequest("Bad servings", PUBLISHED, PUBLIC, Set.of());
        request.setServings(0);

        assertThrows(ConstraintViolationException.class, () -> {
            recipeService.createRecipe(user.getId(), request);
            em.flush();
        });
    }

    // ---------------------------------------------------------------- updateRecipeForUser

    @Test
    void updateRecipe_replacesFieldsStepsIngredientsAndTags() {
        User user = persistUser("owner", "owner@example.com");
        UUID oldTag = createTag(user, "old");
        UUID newTag = createTag(user, "new");

        CreateRecipeRequest create = recipeRequest("Original", PUBLISHED, PUBLIC, Set.of(oldTag));
        create.setSteps(List.of(
            new CreateStepRequest("A", "a"), new CreateStepRequest("B", "b"), new CreateStepRequest("C", "c")));
        Recipe recipe = recipeService.createRecipe(user.getId(), create);
        flushAndClear();

        // Flour is kept (same composite key as before, new quantity), Sugar is dropped, Eggs is added
        UpdateRecipeRequest update = new UpdateRecipeRequest(
            recipe.getId(), "Updated", "New description", 8, 5, 45, "/api/v1/images/new.png",
            PUBLISHED, PRIVATE,
            List.of(new CreateStepRequest("X", "x"), new CreateStepRequest("Y", "y")),
            List.of(new CreateRecipeIngredientRequest("Flour", 4, "cups"),
                    new CreateRecipeIngredientRequest("Eggs", 2, "whole")),
            Set.of(newTag));

        recipeService.updateRecipeForUser(user.getId(), recipe.getId(), update);
        flushAndClear();

        Recipe fetched = recipeRepository.findById(recipe.getId()).orElseThrow();
        assertEquals("Updated", fetched.getTitle());
        assertEquals("New description", fetched.getDescription());
        assertEquals(8, fetched.getServings());
        assertEquals(5, fetched.getPrepTime());
        assertEquals(45, fetched.getCookTime());
        assertEquals("/api/v1/images/new.png", fetched.getImageUrl());
        assertEquals(PRIVATE, fetched.getPublicity());

        // Old steps are removed (orphanRemoval) and new ones are renumbered from 1
        assertEquals(2, stepCountFor(recipe.getId()));
        List<Step> steps = fetched.getSteps();
        assertEquals(List.of("X", "Y"), steps.stream().map(Step::getName).toList());
        assertEquals(List.of(1, 2), steps.stream().map(Step::getStepNumber).toList());

        Map<String, RecipeIngredient> ingredients = recipeIngredientRepository.findByIdRecipeId(recipe.getId()).stream()
            .collect(Collectors.toMap(ri -> ri.getIngredient().getName(), ri -> ri));
        assertEquals(Set.of("flour", "eggs"), ingredients.keySet());
        assertEquals(4, ingredients.get("flour").getQuantity());
        assertEquals("whole", ingredients.get("eggs").getUnit());

        assertEquals(Set.of(newTag), fetched.getTags().stream().map(Tag::getId).collect(Collectors.toSet()));
    }

    @Test
    void updateRecipe_withNullImageUrl_keepsExistingImage() {
        User user = persistUser("owner", "owner@example.com");
        Recipe recipe = createRecipe(user, "Has image", PUBLISHED, PUBLIC, Set.of(), "/api/v1/images/keep.png");
        flushAndClear();

        UpdateRecipeRequest update = updateRequestFrom(recipe.getId(), "Has image", PUBLISHED, PUBLIC);
        update.setImageUrl(null);
        recipeService.updateRecipeForUser(user.getId(), recipe.getId(), update);
        flushAndClear();

        assertEquals("/api/v1/images/keep.png", recipeRepository.findById(recipe.getId()).orElseThrow().getImageUrl());
    }

    @Test
    void updateRecipe_toDraft_forcesPrivate() {
        User user = persistUser("owner", "owner@example.com");
        Recipe recipe = createRecipe(user, "Going back to draft", PUBLISHED, PUBLIC);
        flushAndClear();

        recipeService.updateRecipeForUser(user.getId(), recipe.getId(),
            updateRequestFrom(recipe.getId(), "Going back to draft", DRAFT, PUBLIC));
        flushAndClear();

        Recipe fetched = recipeRepository.findById(recipe.getId()).orElseThrow();
        assertEquals(DRAFT, fetched.getStatus());
        assertEquals(PRIVATE, fetched.getPublicity());
    }

    @Test
    void updateRecipe_byNonOwner_throwsAndLeavesRecipeUnchanged() {
        User owner = persistUser("owner", "owner@example.com");
        User other = persistUser("other", "other@example.com");
        Recipe recipe = createRecipe(owner, "Mine", PUBLISHED, PUBLIC);
        flushAndClear();

        UpdateRecipeRequest update = updateRequestFrom(recipe.getId(), "Hijacked", PUBLISHED, PUBLIC);

        assertThrows(RecipeNotFoundException.class,
            () -> recipeService.updateRecipeForUser(other.getId(), recipe.getId(), update));
        flushAndClear();
        assertEquals("Mine", recipeRepository.findById(recipe.getId()).orElseThrow().getTitle());
    }

    @Test
    void updateRecipe_unknownRecipe_throwsRecipeNotFound() {
        User owner = persistUser("owner", "owner@example.com");
        UUID missing = UUID.randomUUID();

        assertThrows(RecipeNotFoundException.class, () -> recipeService.updateRecipeForUser(owner.getId(), missing,
            updateRequestFrom(missing, "Nothing", PUBLISHED, PUBLIC)));
    }

    // ---------------------------------------------------------------- deleteRecipeForUser

    @Test
    void deleteRecipe_removesRecipeStepsAndJoinRowsButKeepsIngredientsAndTags() {
        User user = persistUser("owner", "owner@example.com");
        UUID tagId = createTag(user, "keep-me");
        Recipe recipe = createRecipe(user, "Doomed", PUBLISHED, PUBLIC, Set.of(tagId), null);
        flushAndClear();
        long ingredientCount = ingredientRepository.count();

        recipeService.deleteRecipeForUser(user.getId(), recipe.getId());
        flushAndClear();

        assertTrue(recipeRepository.findById(recipe.getId()).isEmpty());
        assertEquals(0, stepCountFor(recipe.getId()));
        assertTrue(recipeIngredientRepository.findByIdRecipeId(recipe.getId()).isEmpty());
        assertEquals(ingredientCount, ingredientRepository.count());
        assertTrue(tagRepository.findById(tagId).isPresent());
    }

    @Test
    void deleteRecipe_byNonOwner_throwsNotFoundAndKeepsRecipe() {
        User owner = persistUser("owner", "owner@example.com");
        User other = persistUser("other", "other@example.com");
        Recipe recipe = createRecipe(owner, "Safe", PUBLISHED, PUBLIC);
        flushAndClear();

        assertThrows(RecipeNotFoundException.class,
            () -> recipeService.deleteRecipeForUser(other.getId(), recipe.getId()));
        flushAndClear();

        assertTrue(recipeRepository.findById(recipe.getId()).isPresent());
    }

    // ---------------------------------------------------------------- lookups and listings

    /**
     * Builds one recipe for every status/publicity combination for two users:
     * owner:  pubPublic (tagged), pubPrivate, draft (tagged)
     * other:  otherPubPublic, otherPubPrivate, otherDraft
     */
    @Nested
    class WithSampleData {
        User owner;
        User other;
        UUID ownerTag;
        UUID otherTag;
        Recipe pubPublic, pubPrivate, draft, otherPubPublic, otherPubPrivate, otherDraft;

        @org.junit.jupiter.api.BeforeEach
        void seed() {
            owner = persistUser("owner", "owner@example.com");
            other = persistUser("other", "other@example.com");
            ownerTag = createTag(owner, "dinner");
            otherTag = createTag(other, "dinner");

            pubPublic = createRecipe(owner, "pubPublic", PUBLISHED, PUBLIC, Set.of(ownerTag), "/api/v1/images/a.png");
            pubPrivate = createRecipe(owner, "pubPrivate", PUBLISHED, PRIVATE, Set.of(), "/api/v1/images/b.png");
            draft = createRecipe(owner, "draft", DRAFT, PRIVATE, Set.of(ownerTag), "/api/v1/images/c.png");
            otherPubPublic = createRecipe(other, "otherPubPublic", PUBLISHED, PUBLIC, Set.of(otherTag), "/api/v1/images/d.png");
            otherPubPrivate = createRecipe(other, "otherPubPrivate", PUBLISHED, PRIVATE, Set.of(), "/api/v1/images/e.png");
            otherDraft = createRecipe(other, "otherDraft", DRAFT, PRIVATE, Set.of(), "/api/v1/images/f.png");
            flushAndClear();
        }

        @Test
        void getRecipeForUser_onlyReturnsOwnRecipes() {
            assertTrue(recipeService.getRecipeForUser(owner.getId(), draft.getId()).isPresent());
            assertTrue(recipeService.getRecipeForUser(owner.getId(), otherPubPublic.getId()).isEmpty());
            assertTrue(recipeService.getRecipeForUser(owner.getId(), UUID.randomUUID()).isEmpty());
        }

        @Test
        void getPublicRecipe_onlyReturnsPublishedPublic() {
            assertTrue(recipeService.getPublicRecipe(pubPublic.getId()).isPresent());
            assertTrue(recipeService.getPublicRecipe(pubPrivate.getId()).isEmpty());
            assertTrue(recipeService.getPublicRecipe(draft.getId()).isEmpty());
        }

        // @Test
        // void getPublishedRecipe_returnsPublishedRegardlessOfPublicity() {
        //     assertTrue(recipeService.getPublishedRecipe(pubPublic.getId()).isPresent());
        //     assertTrue(recipeService.getPublishedRecipe(pubPrivate.getId()).isPresent());
        //     assertTrue(recipeService.getPublishedRecipe(draft.getId()).isEmpty());
        // }

        // ---------------------------------------------------------------- listing & search

        private Set<String> ownPublished(UUID tagId, String query) {
            return titles(recipeService.listPublishedRecipesForUser(PAGE, owner.getId(), tagId, query));
        }

        private Set<String> ownDrafts(UUID tagId, String query) {
            return titles(recipeService.listDraftsForUser(owner.getId(), tagId, query, PAGE));
        }

        private Set<String> publicRecipes(UUID tagId, String query) {
            return titles(recipeService.listAllPublicRecipes(tagId, query, PAGE));
        }

        @Test
        void listPublishedRecipesForUser_noFilters_returnsOnlyOwnPublished() {
            assertEquals(Set.of("pubPublic", "pubPrivate"), ownPublished(null, null));
        }

        @Test
        void listPublishedRecipesForUser_filtersByTag() {
            assertEquals(Set.of("pubPublic"), ownPublished(ownerTag, null));
        }

        @Test
        void listDraftsForUser_returnsOnlyOwnDrafts() {
            assertEquals(Set.of("draft"), ownDrafts(null, null));
            assertEquals(Set.of("draft"), ownDrafts(ownerTag, null));
        }

        @Test
        void listOwnRecipes_withAnotherUsersTag_returnsEmpty() {
            assertTrue(ownPublished(otherTag, null).isEmpty());
            assertTrue(ownDrafts(otherTag, null).isEmpty());
        }

        @Test
        void listAllPublicRecipes_noFilters_returnsEveryPublishedPublic() {
            assertEquals(Set.of("pubPublic", "otherPubPublic"), publicRecipes(null, null));
        }

        @Test
        void listAllPublicRecipes_filtersByTag() {
            assertEquals(Set.of("pubPublic"), publicRecipes(ownerTag, null));
            assertEquals(Set.of("otherPubPublic"), publicRecipes(otherTag, null));
        }

        @Test
        void search_isCaseInsensitiveOnTitle() {
            assertEquals(Set.of("pubPublic", "otherPubPublic"), publicRecipes(null, "PUBPUBLIC"));
            assertEquals(Set.of("otherPubPublic"), publicRecipes(null, "oThEr"));
            assertEquals(Set.of("pubPrivate"), ownPublished(null, "PRIVATE"));
            assertEquals(Set.of("draft"), ownDrafts(null, "DRAFT"));
        }

        @Test
        void search_matchesDescription() {
            CreateRecipeRequest request = recipeRequest("Plain title", PUBLISHED, PUBLIC, Set.of());
            request.setDescription("Grandma's secret Lasagna");
            recipeService.createRecipe(owner.getId(), request);
            flushAndClear();

            assertEquals(Set.of("Plain title"), publicRecipes(null, "lasagna"));
            assertEquals(Set.of("Plain title"), ownPublished(null, "LASAGNA"));
        }

        @Test
        void search_withNullDescription_stillMatchesOnTitle() {
            CreateRecipeRequest request = recipeRequest("Soup", PUBLISHED, PUBLIC, Set.of());
            request.setDescription(null);
            recipeService.createRecipe(owner.getId(), request);
            flushAndClear();

            assertEquals(Set.of("Soup"), publicRecipes(null, "soup"));
        }

        @Test
        void search_combinedWithTag() {
            assertEquals(Set.of("pubPublic"), publicRecipes(ownerTag, "pub"));
            assertTrue(publicRecipes(ownerTag, "other").isEmpty());
        }

        @Test
        void search_noMatch_returnsEmpty() {
            assertTrue(publicRecipes(null, "nothing matches this").isEmpty());
        }

        @Test
        void search_emptyString_returnsEverything() {
            assertEquals(Set.of("pubPublic", "otherPubPublic"), publicRecipes(null, ""));
        }

        @Test
        void search_neverLeaksOtherUsersPrivateOrDrafts() {
            assertTrue(publicRecipes(null, "private").isEmpty());
            assertTrue(publicRecipes(null, "draft").isEmpty());
            assertEquals(Set.of("pubPublic", "pubPrivate"), ownPublished(null, "pub"));
        }

        @Test
        void recipeWithTwoTags_isNotDuplicatedAndCountIsCorrect() {
            UUID secondTag = createTag(owner, "quick");
            createRecipe(owner, "twoTags", PUBLISHED, PUBLIC, Set.of(ownerTag, secondTag), null);
            flushAndClear();

            Page<Recipe> page = recipeService.listAllPublicRecipes(null, null, PAGE);
            List<String> titleList = page.stream().map(Recipe::getTitle).toList();

            assertEquals(3, titleList.size(), "rows: " + titleList);
            assertEquals(3, page.getTotalElements());
        }

        @Test
        void listings_respectPageSize() {
            Page<Recipe> firstPage = recipeService.listAllPublicRecipes(null, null, PageRequest.of(0, 1));

            assertEquals(1, firstPage.getContent().size());
            assertEquals(2, firstPage.getTotalElements());
        }

        @Test
        void listings_canBeSortedByTitle() {
            Page<Recipe> page = recipeService.listAllPublicRecipes(null, null,
                PageRequest.of(0, 50, org.springframework.data.domain.Sort.by("title")));

            assertEquals(List.of("otherPubPublic", "pubPublic"), page.stream().map(Recipe::getTitle).toList());
        }

        @Test
        void listings_canBeSortedByTitleWithTagFilter() {
            Page<Recipe> page = recipeService.listAllPublicRecipes(ownerTag, "pub",
                PageRequest.of(0, 50, org.springframework.data.domain.Sort.by("title").descending()));

            assertEquals(List.of("pubPublic"), page.stream().map(Recipe::getTitle).toList());
        }

        @Test
        void canViewImage_ownerCanViewAllOwnImages() {
            assertTrue(recipeService.canViewImage(owner.getId(), "/api/v1/images/a.png"));
            assertTrue(recipeService.canViewImage(owner.getId(), "/api/v1/images/b.png"));
            assertTrue(recipeService.canViewImage(owner.getId(), "/api/v1/images/c.png"));
        }

        @Test
        void canViewImage_othersOnlySeePublishedPublicImages() {
            assertTrue(recipeService.canViewImage(owner.getId(), "/api/v1/images/d.png"));
            assertFalse(recipeService.canViewImage(owner.getId(), "/api/v1/images/e.png"));
            assertFalse(recipeService.canViewImage(owner.getId(), "/api/v1/images/f.png"));
        }

        @Test
        void canViewImage_loggedOutAndUnknownImages() {
            assertTrue(recipeService.canViewImage(null, "/api/v1/images/a.png"));
            assertFalse(recipeService.canViewImage(null, "/api/v1/images/b.png"));
            assertFalse(recipeService.canViewImage(owner.getId(), "/api/v1/images/does-not-exist.png"));
        }
    }

    @Test
    void createRecipe_sameIngredientTwiceWithDifferentCase_doesNotBlowUp() {
        User user = persistUser("dupe", "dupe@example.com");
        CreateRecipeRequest request = recipeRequest("Dupes", PUBLISHED, PUBLIC, Set.of());
        request.setRecipeIngredients(List.of(
            new CreateRecipeIngredientRequest("Salt", 1, "tsp"),
            new CreateRecipeIngredientRequest("salt", 2, "tsp")));

        Recipe created = recipeService.createRecipe(user.getId(), request);
        flushAndClear();

        // The repeat is skipped: one "salt" row, keeping the first entry's quantity
        List<RecipeIngredient> saved = recipeIngredientRepository.findByIdRecipeId(created.getId());
        assertEquals(1, saved.size());
        assertEquals("salt", saved.get(0).getIngredient().getName());
        assertEquals(1, saved.get(0).getQuantity());
        assertEquals("tsp", saved.get(0).getUnit());
    }

    private static UpdateRecipeRequest updateRequestFrom(UUID recipeId, String title,
            DraftStatusEnum status, PublicityStatusEnum publicity) {
        CreateRecipeRequest base = recipeRequest(title, status, publicity, Set.of());
        return new UpdateRecipeRequest(recipeId, base.getTitle(), base.getDescription(), base.getServings(),
            base.getPrepTime(), base.getCookTime(), base.getImageUrl(), status, publicity,
            base.getSteps(), base.getRecipeIngredients(), Set.of());
    }
}
