package com.kbrown.RecipeVault;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import com.kbrown.RecipeVault.config.JpaConfiguration;
import com.kbrown.RecipeVault.domain.AddStepRequest;
import com.kbrown.RecipeVault.domain.RemoveStepRequest;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.InstructionStep;
import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.repositories.RecipeRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.RecipeService;
import com.kbrown.RecipeVault.services.impl.RecipeServiceImpl;

import jakarta.persistence.EntityManager;

// + the same Spring/Jakarta imports as RecipeIngredientServiceContainerTest
//   (@DataJpaTest, @AutoConfigureTestDatabase, @Import, @Autowired, EntityManager)
// + your own types: RecipeService, RecipeServiceImpl, RecipeRepository, UserRepository,
//   User, Recipe, InstructionStep, AddStepRequest, RemoveStepRequest, DraftStatusEnum,
//   PublicityStatusEnum, PostgresTestcontainersConfig, JpaConfiguration

@DataJpaTest (properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({PostgresTestcontainersConfig.class, JpaConfiguration.class, RecipeServiceImpl.class})
class StepIntegrationTest {

    @Autowired RecipeService service;
    @Autowired RecipeRepository recipeRepository;
    @Autowired UserRepository userRepository;
    @Autowired EntityManager em;

    private User owner;
    private User otherUser;
    private Recipe recipe;
    private Recipe waffles;

    @BeforeEach
    void setUp() {
        owner = userRepository.save(newUser("owner"));
        otherUser = userRepository.save(newUser("other"));
        recipe = recipeRepository.save(newRecipe(owner, "Pancakes"));
        waffles = recipeRepository.save(newRecipe(owner, "Waffles"));
        flushAndClear();
    }

    // ------------------------------------------------------------------ addStep

    @Test
    void addStep_firstStep_isNumberedOneAndPersisted() {
        Recipe result = service.addStep(owner.getId(), recipe.getId(), addRequest("Mix the batter"));

        assertThat(result.getInstructionSteps())
            .extracting(InstructionStep::getDescription)
            .containsExactly("Mix the batter");
        assertThat(steps(recipe.getId())).containsExactly("1:Mix the batter");
    }

    @Test
    void addStep_multipleSteps_areNumberedSequentially() {
        addStep(recipe, "Mix");
        addStep(recipe, "Pour");
        addStep(recipe, "Flip");

        assertThat(steps(recipe.getId())).containsExactly("1:Mix", "2:Pour", "3:Flip");
    }

    @Test
    void addStep_numbersStepsPerRecipe() {
        addStep(recipe, "Mix");
        addStep(recipe, "Pour");

        addStep(waffles, "Heat iron");

        assertThat(steps(waffles.getId())).containsExactly("1:Heat iron");
        assertThat(steps(recipe.getId())).containsExactly("1:Mix", "2:Pour");
    }

    @Test
    void addStep_byNonOwner_throwsAndInsertsNothing() {
        assertThatThrownBy(() ->
            service.addStep(otherUser.getId(), recipe.getId(), addRequest("Sneaky")))
            .isInstanceOf(NoSuchElementException.class);

        assertThat(steps(recipe.getId())).isEmpty();
    }

    @Test
    void addStep_unknownRecipe_throws() {
        assertThatThrownBy(() ->
            service.addStep(owner.getId(), UUID.randomUUID(), addRequest("Anything")))
            .isInstanceOf(NoSuchElementException.class);
    }

    // --------------------------------------------------------------- removeStep

    @ParameterizedTest
    @CsvSource({
        "0, '1:Pour,2:Flip'",   // remove first
        "1, '1:Mix,2:Flip'",    // remove middle
        "2, '1:Mix,2:Pour'"     // remove last
    })
    void removeStep_deletesRowAndRenumbersRemainingSteps(int indexToRemove, String expected) {
        List<UUID> ids = seedSteps("Mix", "Pour", "Flip");

        service.removeStep(owner.getId(), recipe.getId(), ids.get(indexToRemove));

        assertThat(steps(recipe.getId())).containsExactly(expected.split(","));
    }

    @Test
    void removeStep_onlyStep_leavesRecipeWithNoSteps() {
        List<UUID> ids = seedSteps("Mix");

        Recipe result = service.removeStep(owner.getId(), recipe.getId(), ids.get(0));

        assertThat(result.getInstructionSteps()).isEmpty();
        assertThat(steps(recipe.getId())).isEmpty();
    }

    @Test
    void removeStep_byNonOwner_throwsAndLeavesStepsAlone() {
        List<UUID> ids = seedSteps("Mix", "Pour");

        assertThatThrownBy(() ->
            service.removeStep(otherUser.getId(), recipe.getId(), ids.get(0)))
            .isInstanceOf(NoSuchElementException.class);

        assertThat(steps(recipe.getId())).containsExactly("1:Mix", "2:Pour");
    }

    @Test
    void removeStep_stepBelongingToAnotherRecipe_throwsAndLeavesBothRecipesAlone() {
        seedSteps("Mix", "Pour");
        addStep(waffles, "Heat iron");
        UUID foreignStepId = stepIds(waffles.getId()).get(0);

        assertThatThrownBy(() ->
            service.removeStep(owner.getId(), recipe.getId(), foreignStepId))
            .isInstanceOf(NoSuchElementException.class);

        assertThat(steps(waffles.getId())).containsExactly("1:Heat iron");
        assertThat(steps(recipe.getId())).containsExactly("1:Mix", "2:Pour");
    }

    @Test
    void removeStep_unknownStepId_throwsAndLeavesStepsAlone() {
        seedSteps("Mix");

        assertThatThrownBy(() ->
            service.removeStep(owner.getId(), recipe.getId(), UUID.randomUUID()))
            .isInstanceOf(NoSuchElementException.class);

        assertThat(steps(recipe.getId())).containsExactly("1:Mix");
    }

    // ------------------------------------------------------------------ helpers

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    /** Calls the service, then flushes and clears so the next call behaves like a separate request. */
    private void addStep(Recipe target, String description) {
        service.addStep(owner.getId(), target.getId(), addRequest(description));
        flushAndClear();
    }

    /** Adds steps through the service and returns their IDs in step-number order. */
    private List<UUID> seedSteps(String... descriptions) {
        for (String description : descriptions) {
            addStep(recipe, description);
        }
        return stepIds(recipe.getId());
    }

    /** Reloads the recipe from the database and returns its steps ordered by step number. */
    private List<InstructionStep> loadSteps(UUID recipeId) {
        flushAndClear();
        return recipeRepository.findById(recipeId).orElseThrow()
            .getInstructionSteps().stream()
            .sorted(Comparator.comparingInt(InstructionStep::getStepNumber))
            .toList();
    }

    /** Steps as "number:description", e.g. "2:Pour". */
    private List<String> steps(UUID recipeId) {
        return loadSteps(recipeId).stream()
            .map(s -> s.getStepNumber() + ":" + s.getDescription())
            .toList();
    }

    private List<UUID> stepIds(UUID recipeId) {
        return loadSteps(recipeId).stream().map(InstructionStep::getId).toList();
    }

    private User newUser(String name) {
        User user = new User();
        user.setUsername(name);
        user.setEmail(name + "@example.com");
        user.setPassword("TestPassword");
        return user;
    }

    private Recipe newRecipe(User user, String title) {
        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setDescription("Test Description");
        recipe.setServings(5);
        recipe.setPrepTime(10);
        recipe.setCookTime(20);
        recipe.setStatus(DraftStatusEnum.DRAFT);
        recipe.setPublicity(PublicityStatusEnum.PUBLIC);
        recipe.setPublisher(user);
        return recipe;
    }

    private AddStepRequest addRequest(String description) {
        AddStepRequest request = new AddStepRequest();
        request.setDescription(description);
        return request;
    }
}
