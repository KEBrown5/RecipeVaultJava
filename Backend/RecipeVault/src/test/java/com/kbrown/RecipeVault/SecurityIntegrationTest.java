package com.kbrown.RecipeVault;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.kbrown.RecipeVault.domain.CreateRecipeIngredientRequest;
import com.kbrown.RecipeVault.domain.CreateRecipeRequest;
import com.kbrown.RecipeVault.domain.CreateStepRequest;
import com.kbrown.RecipeVault.domain.entities.DraftStatusEnum;
import com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.security.RecipeUserDetails;
import com.kbrown.RecipeVault.services.AuthService;
import com.kbrown.RecipeVault.services.RecipeService;

/**
 * Tests the auth setup over HTTP: the SecurityConfig route rules, the JWT filter, and the
 * split between the public and private recipe endpoints.
 *
 * Unlike AbstractIntegrationTest this boots the full app (web layer and security filter chain
 * included). MockMvc runs requests on the test's own thread, so @Transactional still rolls
 * every test back.
 */
@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false",
    "app.image-dir=target/test-images"
})
@AutoConfigureMockMvc
@Import(PostgresTestcontainersConfig.class)
@Transactional
class SecurityIntegrationTest {

    private static final Path IMAGE_DIR = Path.of("target/test-images");

    @Autowired private MockMvc mockMvc;
    @Autowired private AuthService authService;
    @Autowired private RecipeService recipeService;
    @Autowired private UserRepository userRepository;

    private User owner;
    private User otherUser;
    private String ownerToken;
    private String otherToken;

    private Recipe publicRecipe;
    private Recipe privateRecipe;
    private Recipe draftRecipe;

    @BeforeEach
    void setUp() throws IOException {
        owner = persistUser("owner", "owner@example.com");
        otherUser = persistUser("other", "other@example.com");
        ownerToken = authService.generateToken(new RecipeUserDetails(owner));
        otherToken = authService.generateToken(new RecipeUserDetails(otherUser));

        publicRecipe = createRecipe(owner, "Public", DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PUBLIC);
        privateRecipe = createRecipe(owner, "Private", DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PRIVATE);
        draftRecipe = createRecipe(owner, "Draft", DraftStatusEnum.DRAFT, PublicityStatusEnum.PUBLIC);
    }

    @Nested
    class PublicRecipeEndpoint {
        @Test
        void publicRecipe_loggedOut_isReturned() throws Exception {
            mockMvc.perform(get("/api/v1/public/recipes/{id}", publicRecipe.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Public"));
        }

        @Test
        void privateRecipe_isNotFound_evenForOwner() throws Exception {
            mockMvc.perform(get("/api/v1/public/recipes/{id}", privateRecipe.getId()))
                .andExpect(status().isNotFound());
            mockMvc.perform(asUser(get("/api/v1/public/recipes/{id}", privateRecipe.getId()), ownerToken))
                .andExpect(status().isNotFound());
        }

        @Test
        void draftRecipe_isNotFound() throws Exception {
            mockMvc.perform(get("/api/v1/public/recipes/{id}", draftRecipe.getId()))
                .andExpect(status().isNotFound());
        }

        @Test
        void list_loggedOut_onlyContainsPublishedPublicRecipes() throws Exception {
            // The app's Populater seeds its own recipes on startup, so check by title rather than count
            mockMvc.perform(get("/api/v1/public/recipes").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.title == 'Public')]").isNotEmpty())
                .andExpect(jsonPath("$.content[?(@.title == 'Private')]").isEmpty())
                .andExpect(jsonPath("$.content[?(@.title == 'Draft')]").isEmpty())
                .andExpect(jsonPath("$.content[?(@.publicity != 'PUBLIC' || @.status != 'PUBLISHED')]").isEmpty());
        }
    }

    @Nested
    class PrivateRecipeEndpoint {
        @Test
        void loggedOut_isRejected() throws Exception {
            mockMvc.perform(get("/api/v1/recipes/{id}", privateRecipe.getId()))
                .andExpect(status().isForbidden());
        }

        @Test
        void invalidToken_isRejected() throws Exception {
            mockMvc.perform(asUser(get("/api/v1/recipes/{id}", privateRecipe.getId()), "not-a-real-token"))
                .andExpect(status().isForbidden());
        }

        @Test
        void owner_canViewPrivateAndDraftRecipes() throws Exception {
            mockMvc.perform(asUser(get("/api/v1/recipes/{id}", privateRecipe.getId()), ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Private"));
            mockMvc.perform(asUser(get("/api/v1/recipes/{id}", draftRecipe.getId()), ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Draft"));
        }

        @Test
        void otherUser_getsNotFound() throws Exception {
            mockMvc.perform(asUser(get("/api/v1/recipes/{id}", privateRecipe.getId()), otherToken))
                .andExpect(status().isNotFound());
            mockMvc.perform(asUser(get("/api/v1/recipes/{id}", draftRecipe.getId()), otherToken))
                .andExpect(status().isNotFound());
            // Even the public one: this endpoint is only for the user's own recipes
            mockMvc.perform(asUser(get("/api/v1/recipes/{id}", publicRecipe.getId()), otherToken))
                .andExpect(status().isNotFound());
        }
    }

    @Nested
    class PrivateLists {
        @Test
        void loggedOut_isRejected() throws Exception {
            mockMvc.perform(get("/api/v1/recipes")).andExpect(status().isForbidden());
            mockMvc.perform(get("/api/v1/recipes/drafts")).andExpect(status().isForbidden());
            mockMvc.perform(get("/api/v1/auth/getCurrentUser")).andExpect(status().isForbidden());
        }

        @Test
        void owner_seesOwnDrafts_otherUserSeesNone() throws Exception {
            mockMvc.perform(asUser(get("/api/v1/recipes/drafts"), ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Draft"));
            mockMvc.perform(asUser(get("/api/v1/recipes/drafts"), otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
        }

        @Test
        void owner_seesOwnPublishedRecipes_otherUserSeesNone() throws Exception {
            mockMvc.perform(asUser(get("/api/v1/recipes"), ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2));
            mockMvc.perform(asUser(get("/api/v1/recipes"), otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
        }
    }

    @Nested
    class Images {
        private String publicImage;
        private String privateImage;
        private String draftImage;

        @BeforeEach
        void createImages() throws IOException {
            publicImage = writeImage();
            privateImage = writeImage();
            draftImage = writeImage();
            createRecipe(owner, "Public img", DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PUBLIC, publicImage);
            createRecipe(owner, "Private img", DraftStatusEnum.PUBLISHED, PublicityStatusEnum.PRIVATE, privateImage);
            createRecipe(owner, "Draft img", DraftStatusEnum.DRAFT, PublicityStatusEnum.PUBLIC, draftImage);
        }

        @Test
        void publicImage_loggedOut_isServed() throws Exception {
            mockMvc.perform(get("/api/v1/images/{f}", publicImage)).andExpect(status().isOk());
        }

        @Test
        void privateAndDraftImages_loggedOutOrOtherUser_areNotFound() throws Exception {
            for (String image : List.of(privateImage, draftImage)) {
                mockMvc.perform(get("/api/v1/images/{f}", image)).andExpect(status().isNotFound());
                mockMvc.perform(asUser(get("/api/v1/images/{f}", image), otherToken)).andExpect(status().isNotFound());
            }
        }

        @Test
        void privateAndDraftImages_owner_areServed() throws Exception {
            for (String image : List.of(privateImage, draftImage)) {
                mockMvc.perform(asUser(get("/api/v1/images/{f}", image), ownerToken)).andExpect(status().isOk());
            }
        }

        @Test
        void invalidToken_isTreatedAsLoggedOut() throws Exception {
            mockMvc.perform(asUser(get("/api/v1/images/{f}", publicImage), "not-a-real-token"))
                .andExpect(status().isOk());
            mockMvc.perform(asUser(get("/api/v1/images/{f}", privateImage), "not-a-real-token"))
                .andExpect(status().isNotFound());
        }
    }

    private static MockHttpServletRequestBuilder asUser(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token);
    }

    private User persistUser(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword("not-encoded");
        return userRepository.save(user);
    }

    private Recipe createRecipe(User user, String title, DraftStatusEnum status, PublicityStatusEnum publicity) {
        return createRecipe(user, title, status, publicity, null);
    }

    private Recipe createRecipe(User user, String title, DraftStatusEnum status, PublicityStatusEnum publicity,
            String imageFilename) {
        CreateRecipeRequest request = new CreateRecipeRequest(
            title, title + " description", 4, 10, 20,
            imageFilename == null ? null : "/api/v1/images/" + imageFilename,
            status, publicity,
            List.of(new CreateStepRequest("Prep", "Prep the ingredients")),
            List.of(new CreateRecipeIngredientRequest("Flour", 2, "cups")),
            Set.of());
        return recipeService.createRecipe(user.getId(), request);
    }

    // Writes a small file into the test image folder and returns its name
    private static String writeImage() throws IOException {
        Files.createDirectories(IMAGE_DIR);
        String filename = UUID.randomUUID() + ".png";
        Files.write(IMAGE_DIR.resolve(filename), new byte[] {1, 2, 3});
        return filename;
    }
}
