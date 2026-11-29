package com.kbrown.RecipeVault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.kbrown.RecipeVault.config.JpaConfiguration;
import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.CreateRecipeRequest;
import com.kbrown.RecipeVault.domain.CreateStepRequest;
import com.kbrown.RecipeVault.domain.CreateTagRequest;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.Step;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeIngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeRepository;
import com.kbrown.RecipeVault.repositories.StepRepository;
import com.kbrown.RecipeVault.repositories.TagRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.RecipeService;
import com.kbrown.RecipeVault.services.TagService;
import com.kbrown.RecipeVault.services.impl.IngredientServiceImpl;
import com.kbrown.RecipeVault.services.impl.RecipeServiceImpl;
import com.kbrown.RecipeVault.services.impl.TagServiceImpl;
import com.kbrown.RecipeVault.services.impl.UserServiceImpl;

import jakarta.persistence.EntityManager;

@DataJpaTest (properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase (replace = AutoConfigureTestDatabase.Replace.NONE)
@Import ({PostgresTestcontainersConfig.class, JpaConfiguration.class, RecipeServiceImpl.class, 
    IngredientServiceImpl.class, TagServiceImpl.class, UserServiceImpl.class,
    RecipeIntegrationTest.TestBeans.class
})
class RecipeIntegrationTest {

    @Autowired RecipeService recipeService;
    @Autowired TagService tagService;

    @Autowired RecipeRepository recipeRepository;
    @Autowired UserRepository userRepository;
    @Autowired StepRepository stepRepository;
    @Autowired IngredientRepository ingredientRepository;
    @Autowired RecipeIngredientRepository recipeIngredientRepository;
    @Autowired TagRepository tagRepository;

    @Autowired EntityManager em;

    @TestConfiguration
    static class TestBeans {
        @Bean
        PasswordEncoder passwordEncoder() {
            return PasswordEncoderFactories.createDelegatingPasswordEncoder();
        }
    }

    // Test the CreateRecipe Service
    @Test 
    void createRecipe() {
        User user = new User();
        user.setEmail("TestEmail@Gmail.com");
        user.setPassword("Password"); // Not Encrypted
        user.setUsername("TestUsername");
        userRepository.save(user);

        CreateRecipeRequest createRecipeRequest = new CreateRecipeRequest();
        createRecipeRequest.setTitle("TestingCreateRecipeRequest");
        createRecipeRequest.setDescription("This is a test");
        createRecipeRequest.setServings(1);
        createRecipeRequest.setPrepTime(2);
        createRecipeRequest.setCookTime(3);
        createRecipeRequest.setImageUrl("");
        createRecipeRequest.setStatus(DraftStatusEnum.PUBLISHED);
        createRecipeRequest.setPublicity(PublicityStatusEnum.PUBLIC);

        List<CreateStepRequest> createStepRequests = List.of(
            new CreateStepRequest("TitleOne", "DescriptionOne"), 
            new CreateStepRequest("TitleTwo", "DescriptionTwo"), 
            new CreateStepRequest("TitleThree", "DescriptionThree"));
        
        createRecipeRequest.setSteps(createStepRequests);

        List<CreateRecipeIngredientRequest> createRecipeIngredientRequests = List.of(
            new CreateRecipeIngredientRequest("Flour", 2.5, "Cups"),
            new CreateRecipeIngredientRequest("Sugar", 1, "Quart"),
            new CreateRecipeIngredientRequest("Butter", 5, "Cups")
        );

        createRecipeRequest.setRecipeIngredients(createRecipeIngredientRequests);

        // Tags are created on their own first; the recipe only references them by ID
        Set<UUID> tagIds = Set.of("TagOne", "TagTwo", "TagThree").stream()
            .map(name -> tagService.createTagForUser(user.getId(), new CreateTagRequest(name)).getId())
            .collect(Collectors.toSet());

        createRecipeRequest.setTagIds(tagIds);

        // Save the recipe, clear it from the memory cache so that later lookups
        // pull from the database instead
        Recipe recipe = recipeService.createRecipe(user.getId(), createRecipeRequest);
        em.flush();
        em.clear();

        assertEquals("TestingCreateRecipeRequest", recipe.getTitle());
        assertEquals("This is a test", recipe.getDescription());
        assertEquals(1, recipe.getServings());
        assertEquals(2, recipe.getPrepTime());
        assertEquals(3, recipe.getCookTime());
        assertEquals("", recipe.getImageUrl());
        assertEquals(DraftStatusEnum.PUBLISHED, recipe.getStatus());
        assertEquals(PublicityStatusEnum.PUBLIC, recipe.getPublicity());
        assertEquals(user.getId(), recipe.getPublisher().getId());

        assertEquals(3, recipe.getSteps().size());
        int counter = 1;
        for (Step step : recipe.getSteps()) {
            assertEquals(counter, step.getStepNumber());
            assertNotNull(step.getName());
            assertNotNull(step.getDescription());

            // Check that it was properly saved
            Step fetchedStep = stepRepository.findById(step.getId()).get();
            assertNotNull(fetchedStep);
            assertEquals(fetchedStep.getName(), step.getName());
            assertEquals(fetchedStep.getDescription(), step.getDescription());
            assertEquals(recipe.getId(), fetchedStep.getRecipe().getId());

            counter++;
        }

        // Look up the expected quantity/unit for each ingredient by name
        Map<String, CreateRecipeIngredientRequest> expectedIngredients = createRecipeIngredientRequests.stream()
            .collect(Collectors.toMap(CreateRecipeIngredientRequest::getName, Function.identity()));

        assertEquals(3, recipe.getRecipeIngredients().size());
        for (RecipeIngredient recipeIngredient : recipe.getRecipeIngredients()) {
            assertNotNull(recipeIngredient.getIngredient());

            CreateRecipeIngredientRequest expected = expectedIngredients.get(recipeIngredient.getIngredient().getName());
            assertNotNull(expected, "Unexpected ingredient: " + recipeIngredient.getIngredient().getName());
            assertEquals(expected.getQuantity(), recipeIngredient.getQuantity());
            assertEquals(expected.getUnit(), recipeIngredient.getUnit());

            // Check that it was properly saved
            RecipeIngredient fetchedRecipeIngredient = recipeIngredientRepository
                .findById(recipeIngredient.getId()).get();
            assertNotNull(fetchedRecipeIngredient);
            assertEquals(recipeIngredient.getIngredient().getId(), fetchedRecipeIngredient.getIngredient().getId());
            assertEquals(recipeIngredient.getQuantity(), fetchedRecipeIngredient.getQuantity());
            assertEquals(recipeIngredient.getUnit(), fetchedRecipeIngredient.getUnit());
            assertEquals(recipe.getId(), fetchedRecipeIngredient.getRecipe().getId());
        }

        assertEquals(3, recipe.getTags().size());
        assertEquals(tagIds, recipe.getTags().stream().map(Tag::getId).collect(Collectors.toSet()));
        // TagService normalizes names to lowercase
        assertEquals(Set.of("tagone", "tagtwo", "tagthree"),
            recipe.getTags().stream().map(Tag::getName).collect(Collectors.toSet()));
        for (Tag tag : recipe.getTags()) {
            assertNotNull(tag.getName());
            assertNotNull(tag.getOwner());

            Tag fetchedTag = tagRepository.findById(tag.getId()).get();
            assertNotNull(fetchedTag);
            assertEquals(tag.getName(), fetchedTag.getName());
            assertEquals(user.getId(), fetchedTag.getOwner().getId());
            assertEquals(tag.getId(), fetchedTag.getId());
        }
    }
}
