package com.kbrown.RecipeVault.util;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.Ingredient;
import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
import com.kbrown.RecipeVault.domain.entities.Step;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.impl.LocalImageStorageService;

// Populates the database with example data for testing
// Command Line Runner runs at startup
// Each piece is only created if it's missing, so restarts don't duplicate anything
@Component
public class Populater implements CommandLineRunner {
    private static final String TEST_EMAIL = "TestEmail@gmail.com";

    // Lives in the git-ignored uploads/images folder, served by ImageController
    private static final String SEED_IMAGE_URL = LocalImageStorageService.URL_PREFIX + "seed-cookie.jpg";

    private final IngredientRepository ingredientRepository;
    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Populater(IngredientRepository ingredientRepository, UserRepository userRepository,
            RecipeRepository recipeRepository) {
        this.ingredientRepository = ingredientRepository;
        this.userRepository = userRepository;
        this.recipeRepository = recipeRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (ingredientRepository.count() == 0) {
            ingredientRepository.saveAll(List.of(
                new Ingredient(null, "Flour", null),
                new Ingredient(null, "Chocolate Chips", null),
                new Ingredient(null, "Butter", null)
            ));
        }

        User user = userRepository.findByEmail(TEST_EMAIL).orElseGet(() -> {
            User newUser = new User();
            newUser.setUsername("Tester");
            newUser.setEmail(TEST_EMAIL);
            newUser.setPassword(passwordEncoder.encode("Password"));
            return userRepository.save(newUser);
        });

        // Only seed the recipe if the test user doesn't have any yet
        if (recipeRepository.findByPublisherId(user.getId(), Pageable.ofSize(1)).isEmpty()) {
            recipeRepository.save(createDummyRecipe(user));
        }
    }

    private Recipe createDummyRecipe(User user) {
        Recipe recipe = new Recipe();
        recipe.setTitle("Chocolate Chip Cookies");
        recipe.setDescription("Classic chewy cookies. Seeded at startup for testing.");
        recipe.setServings(24);
        recipe.setPrepTime(15);
        recipe.setCookTime(12);
        recipe.setImageUrl(SEED_IMAGE_URL);
        recipe.setStatus(DraftStatusEnum.PUBLISHED);
        recipe.setPublicity(PublicityStatusEnum.PUBLIC);
        recipe.setPublisher(user);
        recipe.setCreatedAt(LocalDateTime.now());
        recipe.setUpdatedAt(LocalDateTime.now());

        addIngredient(recipe, "Flour", 2.25, "cups");
        addIngredient(recipe, "Butter", 1, "cup");
        addIngredient(recipe, "Chocolate Chips", 2, "cups");

        addStep(recipe, "Preheat", "Preheat the oven to 375°F (190°C).");
        addStep(recipe, "Mix", "Cream the butter, then stir in the flour until combined.");
        addStep(recipe, "Fold", "Fold in the chocolate chips.");
        addStep(recipe, "Bake", "Scoop onto a baking sheet and bake for 10-12 minutes until golden.");

        return recipe;
    }

    // Reuses the seeded ingredient if it exists, otherwise creates it
    private void addIngredient(Recipe recipe, String name, double quantity, String unit) {
        Ingredient ingredient = ingredientRepository.findByNameIgnoreCase(name)
            .orElseGet(() -> ingredientRepository.save(new Ingredient(null, name, null)));

        RecipeIngredient recipeIngredient = new RecipeIngredient(recipe, ingredient);
        recipeIngredient.setQuantity(quantity);
        recipeIngredient.setUnit(unit);
        recipe.getRecipeIngredients().add(recipeIngredient);
    }

    // Step numbers follow the order the steps are added in
    private void addStep(Recipe recipe, String name, String description) {
        Step step = new Step();
        step.setName(name);
        step.setDescription(description);
        step.setStepNumber(recipe.getSteps().size() + 1);
        step.setRecipe(recipe);
        recipe.getSteps().add(step);
    }
}
