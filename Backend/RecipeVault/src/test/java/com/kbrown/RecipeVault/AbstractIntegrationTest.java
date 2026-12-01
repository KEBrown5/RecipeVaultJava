package com.kbrown.RecipeVault;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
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
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.repositories.IngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeIngredientRepository;
import com.kbrown.RecipeVault.repositories.RecipeRepository;
import com.kbrown.RecipeVault.repositories.StepRepository;
import com.kbrown.RecipeVault.repositories.TagRepository;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.security.RecipeUserDetailsService;
import com.kbrown.RecipeVault.services.RecipeService;
import com.kbrown.RecipeVault.services.TagService;
import com.kbrown.RecipeVault.services.impl.AuthServiceImpl;
import com.kbrown.RecipeVault.services.impl.IngredientServiceImpl;
import com.kbrown.RecipeVault.services.impl.LocalImageStorageService;
import com.kbrown.RecipeVault.services.impl.RecipeIngredientServiceImpl;
import com.kbrown.RecipeVault.services.impl.RecipeServiceImpl;
import com.kbrown.RecipeVault.services.impl.TagServiceImpl;
import com.kbrown.RecipeVault.services.impl.UserServiceImpl;

import jakarta.persistence.EntityManager;

/**
 * Shared setup for the database integration tests.
 *
 * Every test class extends this one and uses the exact same annotations/imports, so Spring
 * builds the application context (and starts the Postgres Testcontainer) once and reuses it
 * for every class. @DataJpaTest wraps each test in a transaction that is rolled back at the
 * end, so tests never see each other's data.
 */
@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false",
    "app.image-dir=target/test-images"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({
    PostgresTestcontainersConfig.class,
    JpaConfiguration.class,
    RecipeServiceImpl.class,
    IngredientServiceImpl.class,
    RecipeIngredientServiceImpl.class,
    TagServiceImpl.class,
    UserServiceImpl.class,
    AuthServiceImpl.class,
    LocalImageStorageService.class,
    AbstractIntegrationTest.SecurityTestBeans.class
})
public abstract class AbstractIntegrationTest {

    // The security beans normally come from SecurityConfig, which also pulls in the whole
    // web/filter chain. These are the same beans, built without the web layer
    @TestConfiguration
    static class SecurityTestBeans {
        @Bean
        PasswordEncoder passwordEncoder() {
            return PasswordEncoderFactories.createDelegatingPasswordEncoder();
        }

        @Bean
        UserDetailsService userDetailsService(UserRepository userRepository) {
            return new RecipeUserDetailsService(userRepository);
        }

        @Bean
        AuthenticationManager authenticationManager(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
            DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
            provider.setPasswordEncoder(passwordEncoder);
            return new ProviderManager(provider);
        }
    }

    @Autowired protected RecipeService recipeService;
    @Autowired protected TagService tagService;

    @Autowired protected UserRepository userRepository;
    @Autowired protected RecipeRepository recipeRepository;
    @Autowired protected StepRepository stepRepository;
    @Autowired protected IngredientRepository ingredientRepository;
    @Autowired protected RecipeIngredientRepository recipeIngredientRepository;
    @Autowired protected TagRepository tagRepository;

    @Autowired protected EntityManager em;

    // Writes pending changes to the database and empties the persistence context,
    // so later lookups really read from Postgres instead of Hibernate's in-memory cache
    protected void flushAndClear() {
        em.flush();
        em.clear();
    }

    // Saves a user directly through the repository (password is not encoded)
    protected User persistUser(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword("not-encoded");
        return userRepository.save(user);
    }

    protected UUID createTag(User owner, String name) {
        return tagService.createTagForUser(owner.getId(), new CreateTagRequest(name)).getId();
    }

    // A valid recipe request with two steps and two ingredients
    protected static CreateRecipeRequest recipeRequest(String title, DraftStatusEnum status,
            PublicityStatusEnum publicity, Set<UUID> tagIds) {
        return new CreateRecipeRequest(
            title,
            title + " description",
            4, 10, 20,
            null,
            status,
            publicity,
            List.of(
                new CreateStepRequest("Prep", "Prep the ingredients"),
                new CreateStepRequest("Cook", "Cook everything")),
            List.of(
                new CreateRecipeIngredientRequest("Flour", 2, "cups"),
                new CreateRecipeIngredientRequest("Sugar", 1, "cup")),
            tagIds);
    }

    protected Recipe createRecipe(User owner, String title, DraftStatusEnum status,
            PublicityStatusEnum publicity, Set<UUID> tagIds, String imageUrl) {
        CreateRecipeRequest request = recipeRequest(title, status, publicity, tagIds);
        request.setImageUrl(imageUrl);
        return recipeService.createRecipe(owner.getId(), request);
    }

    protected Recipe createRecipe(User owner, String title, DraftStatusEnum status, PublicityStatusEnum publicity) {
        return createRecipe(owner, title, status, publicity, Set.of(), null);
    }
}
