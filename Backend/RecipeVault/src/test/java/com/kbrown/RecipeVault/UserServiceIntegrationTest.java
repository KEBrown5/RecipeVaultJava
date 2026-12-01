package com.kbrown.RecipeVault;

import static com.kbrown.RecipeVault.domain.entities.DraftStatusEnum.PUBLISHED;
import static com.kbrown.RecipeVault.domain.entities.PublicityStatusEnum.PUBLIC;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.kbrown.RecipeVault.domain.CreateUserRequest;
import com.kbrown.RecipeVault.domain.UpdatePasswordRequest;
import com.kbrown.RecipeVault.domain.UpdateUserRequest;
import com.kbrown.RecipeVault.domain.entities.Recipe;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.UpdatePasswordException;
import com.kbrown.RecipeVault.exceptions.UserException;
import com.kbrown.RecipeVault.exceptions.UserNotFoundException;
import com.kbrown.RecipeVault.services.UserService;

class UserServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired UserService userService;
    @Autowired PasswordEncoder passwordEncoder;

    private User register(String username, String email, String password) {
        return userService.createUser(new CreateUserRequest(username, email, password, password));
    }

    // ---------------------------------------------------------------- createUser

    @Test
    void createUser_savesUserWithEncodedPassword() {
        User created = register("alice", "alice@example.com", "s3cret!");
        flushAndClear();

        User fetched = userRepository.findById(created.getId()).orElseThrow();
        assertEquals("alice", fetched.getUsername());
        assertEquals("alice@example.com", fetched.getEmail());
        assertNotEquals("s3cret!", fetched.getPassword(), "Password must not be stored in plain text");
        assertTrue(passwordEncoder.matches("s3cret!", fetched.getPassword()));
        assertNotNull(fetched.getCreatedAt());
        assertNotNull(fetched.getUpdatedAt());
    }

    @Test
    void createUser_mismatchedPasswords_throws() {
        CreateUserRequest request = new CreateUserRequest("bob", "bob@example.com", "one", "two");

        assertThrows(UserException.class, () -> userService.createUser(request));
        assertTrue(userRepository.findByEmail("bob@example.com").isEmpty());
    }

    @Test
    void createUser_duplicateEmail_throws() {
        register("alice", "alice@example.com", "pw");
        flushAndClear();

        assertThrows(UserException.class, () -> register("alice2", "alice@example.com", "pw"));
    }

    // ---------------------------------------------------------------- lookups

    @Test
    void getUserById_returnsUser() {
        User created = register("alice", "alice@example.com", "pw");
        flushAndClear();

        assertEquals("alice", userService.getUserById(created.getId()).getUsername());
    }

    @Test
    void getUserById_unknownId_throwsUserNotFound() {
        assertThrows(UserNotFoundException.class, () -> userService.getUserById(UUID.randomUUID()));
    }

    @Test
    void findByEmail_returnsUser() {
        User created = register("alice", "alice@example.com", "pw");
        flushAndClear();

        assertEquals(created.getId(), userService.findByEmail("alice@example.com").getId());
    }

    @Test
    void findByEmail_unknownEmail_throwsUserNotFound() {
        assertThrows(UserNotFoundException.class, () -> userService.findByEmail("nobody@example.com"));
    }

    @Test
    void listAllUsers_isPaged() {
        register("a", "a@example.com", "pw");
        register("b", "b@example.com", "pw");
        register("c", "c@example.com", "pw");
        flushAndClear();

        Page<User> page = userService.listAllUsers(PageRequest.of(0, 2));
        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    // ---------------------------------------------------------------- updateUser

    @Test
    void updateUser_changesUsernameAndEmail() {
        User created = register("alice", "alice@example.com", "pw");
        flushAndClear();

        userService.updateUser(new UpdateUserRequest("alice-renamed", "new@example.com"), created.getId());
        flushAndClear();

        User fetched = userRepository.findById(created.getId()).orElseThrow();
        assertEquals("alice-renamed", fetched.getUsername());
        assertEquals("new@example.com", fetched.getEmail());
    }

    @Test
    void updateUser_keepingOwnEmail_isAllowed() {
        User created = register("alice", "alice@example.com", "pw");
        flushAndClear();

        userService.updateUser(new UpdateUserRequest("alice-renamed", "alice@example.com"), created.getId());
        flushAndClear();

        assertEquals("alice-renamed", userRepository.findById(created.getId()).orElseThrow().getUsername());
    }

    @Test
    void updateUser_toAnotherUsersEmail_throwsAndLeavesUserUnchanged() {
        register("alice", "alice@example.com", "pw");
        User bob = register("bob", "bob@example.com", "pw");
        flushAndClear();

        UpdateUserRequest request = new UpdateUserRequest("bob", "alice@example.com");
        assertThrows(UserException.class, () -> userService.updateUser(request, bob.getId()));
        flushAndClear();

        assertEquals("bob@example.com", userRepository.findById(bob.getId()).orElseThrow().getEmail());
    }

    @Test
    void updateUser_unknownId_throwsUserNotFound() {
        UpdateUserRequest request = new UpdateUserRequest("ghost", "ghost@example.com");

        assertThrows(UserNotFoundException.class, () -> userService.updateUser(request, UUID.randomUUID()));
    }

    // ---------------------------------------------------------------- updatePassword

    @Test
    void updatePassword_storesNewEncodedPassword() {
        User created = register("alice", "alice@example.com", "old-password");
        flushAndClear();

        userService.updatePassword(new UpdatePasswordRequest("new-password", "new-password"), created.getId());
        flushAndClear();

        String stored = userRepository.findById(created.getId()).orElseThrow().getPassword();
        assertTrue(passwordEncoder.matches("new-password", stored));
    }

    @Test
    void updatePassword_mismatch_throwsAndKeepsOldPassword() {
        User created = register("alice", "alice@example.com", "old-password");
        flushAndClear();

        assertThrows(UpdatePasswordException.class, () -> userService.updatePassword(
            new UpdatePasswordRequest("one", "two"), created.getId()));
        flushAndClear();

        String stored = userRepository.findById(created.getId()).orElseThrow().getPassword();
        assertTrue(passwordEncoder.matches("old-password", stored));
    }

    @Test
    void updatePassword_unknownId_throwsUserNotFound() {
        UpdatePasswordRequest request = new UpdatePasswordRequest("pw", "pw");

        assertThrows(UserNotFoundException.class, () -> userService.updatePassword(request, UUID.randomUUID()));
    }

    // ---------------------------------------------------------------- deleteUserById

    @Test
    void deleteUser_cascadesToRecipesStepsTagsAndJoinRows_butKeepsIngredients() {
        User user = register("alice", "alice@example.com", "pw");
        UUID tagId = createTag(user, "favourites");
        Recipe recipe = createRecipe(user, "Alice's recipe", PUBLISHED, PUBLIC, Set.of(tagId), "/api/v1/images/x.png");
        flushAndClear();
        long ingredientCount = ingredientRepository.count();

        userService.deleteUserById(user.getId());
        flushAndClear();

        assertTrue(userRepository.findById(user.getId()).isEmpty());
        assertTrue(recipeRepository.findById(recipe.getId()).isEmpty());
        assertTrue(tagRepository.findById(tagId).isEmpty());
        assertTrue(recipeIngredientRepository.findByIdRecipeId(recipe.getId()).isEmpty());
        assertEquals(0L, em.createQuery("select count(s) from Step s where s.recipe.id = :id", Long.class)
            .setParameter("id", recipe.getId()).getSingleResult());
        assertEquals(ingredientCount, ingredientRepository.count(), "Shared ingredients must survive");
    }

    @Test
    void deleteUser_leavesOtherUsersDataAlone() {
        User alice = register("alice", "alice@example.com", "pw");
        User bob = register("bob", "bob@example.com", "pw");
        Recipe bobsRecipe = createRecipe(bob, "Bob's recipe", PUBLISHED, PUBLIC);
        flushAndClear();

        userService.deleteUserById(alice.getId());
        flushAndClear();

        assertTrue(userRepository.findById(bob.getId()).isPresent());
        assertTrue(recipeRepository.findById(bobsRecipe.getId()).isPresent());
    }

    @Test
    void deleteUser_unknownId_throwsUserNotFound() {
        assertThrows(UserNotFoundException.class, () -> userService.deleteUserById(UUID.randomUUID()));
    }
}
