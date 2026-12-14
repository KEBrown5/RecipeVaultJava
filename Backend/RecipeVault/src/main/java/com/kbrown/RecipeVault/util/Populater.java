package com.kbrown.RecipeVault.util;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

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
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeRepository;
import com.kbrown.RecipeVault.repositories.TagRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.IngredientService;
import com.kbrown.RecipeVault.services.impl.LocalImageStorageService;

// Populates the database with example data for testing
// Command Line Runner runs at startup
// Each piece is only created if it's missing, so restarts don't duplicate anything
@Component
public class Populater implements CommandLineRunner {
    private static final String TEST_EMAIL = "TestEmail@gmail.com";
    private static final String OTHER_EMAIL = "OtherTester@gmail.com";

    // Lives in the git-ignored uploads/images folder, served by ImageController
    private static final String SEED_IMAGE_URL = LocalImageStorageService.URL_PREFIX + "seed-cookie.jpg";

    private final IngredientRepository ingredientRepository;
    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;
    private final TagRepository tagRepository;
    private final IngredientService ingredientService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Populater(IngredientRepository ingredientRepository, UserRepository userRepository,
            RecipeRepository recipeRepository, TagRepository tagRepository,
            IngredientService ingredientService) {
        this.ingredientRepository = ingredientRepository;
        this.userRepository = userRepository;
        this.recipeRepository = recipeRepository;
        this.tagRepository = tagRepository;
        this.ingredientService = ingredientService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (ingredientRepository.count() == 0) {
            List.of("Flour", "Chocolate Chips", "Butter").forEach(ingredientService::findOrCreate);
        }

        User user = findOrCreateUser("Tester", TEST_EMAIL);
        // Second user so the public page can be checked against recipes the logged in user doesn't own
        User otherUser = findOrCreateUser("OtherTester", OTHER_EMAIL);

        if (tagRepository.count() == 0) {
            seedTags(user);
        }

        seedTesterRecipes(user);
        seedOtherUserRecipes(otherUser);
    }

    private User findOrCreateUser(String username, String email) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setPassword(passwordEncoder.encode("Password"));
            return userRepository.save(newUser);
        });
    }

    // Add tags for the user
    private void seedTags(User user) {
        Tag tag = new Tag();
        tag.setName("TestTagOne");
        tag.setOwner(user);
        tagRepository.save(tag);

        Tag secondTag = new Tag();
        secondTag.setName("TestTagTwo");
        secondTag.setOwner(user);
        tagRepository.save(secondTag);
    }

    // Covers every status/publicity combination for the main test user
    private void seedTesterRecipes(User user) {
        Set<String> existing = existingTitles(user);

        seedRecipe(user, existing, "Chocolate Chip Cookies", "Classic chewy cookies. Seeded at startup for testing.",
            24, 15, 12, SEED_IMAGE_URL, DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PUBLIC, recipe -> {
                addIngredient(recipe, "Flour", 2.25, "cups");
                addIngredient(recipe, "Butter", 1, "cup");
                addIngredient(recipe, "Chocolate Chips", 2, "cups");

                addStep(recipe, "Preheat", "Preheat the oven to 375°F (190°C).");
                addStep(recipe, "Mix", "Cream the butter, then stir in the flour until combined.");
                addStep(recipe, "Fold", "Fold in the chocolate chips.");
                addStep(recipe, "Bake", "Scoop onto a baking sheet and bake for 10-12 minutes until golden.");
            });

        seedRecipe(user, existing, "Grandma's Secret Chili", "Published but private. Only Tester should see this.",
            6, 20, 90, null, DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PRIVATE, recipe -> {
                addIngredient(recipe, "Ground Beef", 2, "lbs");
                addIngredient(recipe, "Kidney Beans", 2, "cans");
                addIngredient(recipe, "Chili Powder", 3, "tbsp");

                addStep(recipe, "Brown", "Brown the ground beef in a large pot and drain the fat.");
                addStep(recipe, "Simmer", "Add the beans and chili powder, then simmer for 90 minutes.");
            });

        seedRecipe(user, existing, "Banana Bread (WIP)", "Private draft. Should NOT appear on the public page yet.",
            10, 15, 60, null, DraftStatusEnum.DRAFT, PublicityStatusEnum.PRIVATE, recipe -> {
                addIngredient(recipe, "Flour", 2, "cups");
                addIngredient(recipe, "Banana", 3, "whole");

                addStep(recipe, "Mash", "Mash the bananas until smooth.");
            });

        seedRecipe(user, existing, "Untitled Smoothie Idea", "Private draft. Only Tester should see this.",
            1, 5, 1, null, DraftStatusEnum.DRAFT, PublicityStatusEnum.PRIVATE, recipe -> {
                addIngredient(recipe, "Banana", 1, "whole");
                addIngredient(recipe, "Milk", 1, "cup");
            });
    }

    // Recipes owned by someone else: only the published + public ones should be visible to Tester
    private void seedOtherUserRecipes(User user) {
        Set<String> existing = existingTitles(user);

        seedRecipe(user, existing, "Garlic Butter Pasta", "Another user's public recipe. Should appear on the public page.",
            4, 10, 15, null, DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PUBLIC, recipe -> {
                addIngredient(recipe, "Spaghetti", 1, "lb");
                addIngredient(recipe, "Butter", 0.5, "cup");
                addIngredient(recipe, "Garlic", 6, "cloves");

                addStep(recipe, "Boil", "Cook the spaghetti in salted water until al dente.");
                addStep(recipe, "Sauce", "Melt the butter and gently cook the minced garlic for 2 minutes.");
                addStep(recipe, "Toss", "Toss the pasta in the garlic butter and serve.");
            });

        seedRecipe(user, existing, "Pancakes", "Another user's public recipe. Should appear on the public page.",
            4, 10, 15, null, DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PUBLIC, recipe -> {
                addIngredient(recipe, "Flour", 1.5, "cups");
                addIngredient(recipe, "Milk", 1.25, "cups");
                addIngredient(recipe, "Butter", 3, "tbsp");

                addStep(recipe, "Whisk", "Whisk the flour, milk and melted butter into a smooth batter.");
                addStep(recipe, "Cook", "Pour onto a hot griddle and flip when bubbles form.");
            });

        seedRecipe(user, existing, "OtherTester's Private Curry", "Another user's private recipe. Tester should NEVER see this.",
            4, 15, 40, null, DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PRIVATE, recipe -> {
                addIngredient(recipe, "Chicken", 1.5, "lbs");
                addIngredient(recipe, "Curry Paste", 3, "tbsp");

                addStep(recipe, "Simmer", "Simmer the chicken in curry paste and coconut milk for 30 minutes.");
            });

        seedRecipe(user, existing, "OtherTester's Draft Tacos", "Another user's private draft. Tester should NEVER see this.",
            4, 10, 10, null, DraftStatusEnum.DRAFT, PublicityStatusEnum.PRIVATE, recipe -> {
                addIngredient(recipe, "Tortillas", 8, "whole");
            });
    }

    private Set<String> existingTitles(User user) {
        return recipeRepository.findByPublisherId(user.getId(), Pageable.unpaged()).stream()
            .map(Recipe::getTitle)
            .collect(Collectors.toSet());
    }

    // Skips recipes the user already has (by title), so new seeds still get added to an existing database
    private void seedRecipe(User user, Set<String> existingTitles, String title, String description,
            int servings, int prepTime, int cookTime, String imageUrl,
            DraftStatusEnum status, PublicityStatusEnum publicity, Consumer<Recipe> content) {
        if (existingTitles.contains(title)) {
            return;
        }

        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setDescription(description);
        recipe.setServings(servings);
        recipe.setPrepTime(prepTime);
        recipe.setCookTime(cookTime);
        recipe.setImageUrl(imageUrl);
        recipe.setStatus(status);
        recipe.setPublicity(publicity);
        recipe.setPublisher(user);
        recipe.setCreatedAt(LocalDateTime.now());
        recipe.setUpdatedAt(LocalDateTime.now());

        content.accept(recipe);
        recipeRepository.save(recipe);
    }

    // Reuses the seeded ingredient if it exists, otherwise creates it
    private void addIngredient(Recipe recipe, String name, double quantity, String unit) {
        // Goes through the service so seeded names are normalized the same way as user input
        Ingredient ingredient = ingredientService.findOrCreate(name);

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
