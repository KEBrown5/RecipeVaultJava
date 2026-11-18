// package com.kbrown.RecipeVault;

// import static org.assertj.core.api.Assertions.assertThat;
// import static org.assertj.core.api.Assertions.assertThatThrownBy;

// import com.kbrown.RecipeVault.config.JpaConfiguration;

// import java.sql.Connection;
// import java.util.List;

// import javax.sql.DataSource;

// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
// import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
// import org.springframework.context.annotation.Import;

// import jakarta.persistence.EntityManager;

// import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
// import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
// import com.kbrown.RecipeVault.domain.entities.Ingredient;
// import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;
// import com.kbrown.RecipeVault.domain.entities.Recipe;
// import com.kbrown.RecipeVault.domain.entities.RecipeIngredient;
// import com.kbrown.RecipeVault.domain.entities.User;
// import com.kbrown.RecipeVault.repositories.IngredientRepository;
// import com.kbrown.RecipeVault.repositories.RecipeRepository;
// import com.kbrown.RecipeVault.repositories.UserRepository;
// import com.kbrown.RecipeVault.services.RecipeIngredientService;
// import com.kbrown.RecipeVault.services.impl.RecipeIngredientServiceImpl;

// @DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
// @AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
// @Import({PostgresTestcontainersConfig.class, JpaConfiguration.class, RecipeIngredientServiceImpl.class})
// class RecipeIngredientServiceContainerTest {

//     @Autowired RecipeIngredientService service;
//     @Autowired RecipeRepository recipeRepository;
//     @Autowired UserRepository userRepository;
//     @Autowired IngredientRepository ingredientRepository;
//     @Autowired EntityManager em;
//     @Autowired DataSource dataSource;

//     @Test
//     void isActuallyRunningAgainstTheContainer() throws Exception {
//         try (Connection c = dataSource.getConnection()) {
//             assertThat(c.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
//             assertThat(c.getCatalog()).isEqualTo("recipevault_test");
//         }
//     }

//     @Test
//     void addIngredient_persistsRowAndListsItBack() {
//         User user = userRepository.save(newUser());
//         Recipe recipe = recipeRepository.save(newRecipe(user));
//         Ingredient flour = ingredientRepository.save(newIngredient("Flour"));
//         Ingredient bakingSoda = ingredientRepository.save(newIngredient("bakingSoda"));

//         em.flush();
//         em.clear();

//         service.addIngredientToRecipe(recipe.getId(), recipe.getPublisher().getId(), new CreateRecipeIngredientRequest(flour.getId(), 2, "cups"));
//         service.addIngredientToRecipe(recipe.getId(), recipe.getPublisher().getId(), new CreateRecipeIngredientRequest(bakingSoda.getId(), 3, "tbsp"));
//         em.flush();
//         em.clear();

//         List<RecipeIngredient> result = service.getIngredients(recipe.getId());
//         assertThat(result).hasSize(2);
        
//         assertThat(result.get(0).getIngredient().getName()).isEqualTo("Flour");
//         assertThat(result.get(0).getQuantity()).isEqualTo(2);
//         assertThat(result.get(0).getUnit()).isEqualTo("cups");

//         assertThat(result.get(1).getIngredient().getName()).isEqualTo("bakingSoda");
//         assertThat(result.get(1).getQuantity()).isEqualTo(3);
//         assertThat(result.get(1).getUnit()).isEqualTo("tbsp");
//     }

//     // @Test
//     // void addIngredient_twice_throwsDuplicate() {
//     //     User user = new User();
//     //     Recipe recipe = recipeRepository.save(newRecipe(user));
//     //     Ingredient flour = ingredientRepository.save(newIngredient("Flour"));
//     //     var request = new AddRecipeIngredientRequest(flour.getId(), 2, "cups");

//     //     service.addIngredient(recipe.getId(), request);

//     //     assertThatThrownBy(() -> service.addIngredient(recipe.getId(), request))
//     //             .isInstanceOf(DuplicateResourceException.class);
//     // }

//     @Test
//     void removeIngredient_deletesTheRow() {
//         User user = userRepository.save(newUser());
//         Recipe recipe = recipeRepository.save(newRecipe(user));
//         Ingredient flour = ingredientRepository.save(newIngredient("Flour"));

//         service.addIngredientToRecipe(recipe.getId(), user.getId(), new CreateRecipeIngredientRequest(flour.getId(), 2, "cups"));

//         service.removeIngredientFromRecipe(recipe.getId(), flour.getId());
//         em.flush();
//         em.clear();

//         assertThat(service.getIngredients(recipe.getId())).isEmpty();
//     }

//     private User newUser() {
//         User user = new User();
//         user.setUsername("TestUsername");
//         user.setEmail("TestEmail@gmail.com");
//         user.setPassword("TestPassword");
//         return user;
//     }

//     private Recipe newRecipe(User user) {
//         Recipe recipe = new Recipe();
//         recipe.setTitle("Test Title");
//         recipe.setDescription("Test Description");
//         recipe.setServings(5);
//         recipe.setPrepTime(10);
//         recipe.setCookTime(20);
//         recipe.setStatus(DraftStatusEnum.DRAFT);
//         recipe.setPublicity(PublicityStatusEnum.PUBLIC);
//         recipe.setPublisher(user);
//         return recipe;
//     }

//     private Ingredient newIngredient(String name) {
//         Ingredient ingredient = new Ingredient();
//         ingredient.setName(name);
//         ingredient.setNotes("Test Notes");
//         return ingredient;
//     }
// }
