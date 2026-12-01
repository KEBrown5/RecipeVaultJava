package com.kbrown.RecipeVault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.kbrown.RecipeVault.domain.CreateUserRequest;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.AuthException;
import com.kbrown.RecipeVault.security.RecipeUserDetails;
import com.kbrown.RecipeVault.services.AuthService;
import com.kbrown.RecipeVault.services.UserService;

import io.jsonwebtoken.JwtException;

class AuthServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired AuthService authService;
    @Autowired UserService userService;

    private User register(String email, String password) {
        User user = userService.createUser(new CreateUserRequest("user", email, password, password));
        flushAndClear();
        return user;
    }

    @Test
    void authenticate_validCredentials_returnsUserDetails() {
        User user = register("alice@example.com", "correct-horse");

        UserDetails details = authService.authenticate("alice@example.com", "correct-horse");

        assertEquals("alice@example.com", details.getUsername());
        RecipeUserDetails recipeDetails = assertInstanceOf(RecipeUserDetails.class, details);
        assertEquals(user.getId(), recipeDetails.getId());
    }

    @Test
    void authenticate_wrongPassword_throwsAuthException() {
        register("alice@example.com", "correct-horse");

        assertThrows(AuthException.class, () -> authService.authenticate("alice@example.com", "wrong"));
    }

    @Test
    void authenticate_unknownEmail_throwsAuthException() {
        assertThrows(AuthException.class, () -> authService.authenticate("nobody@example.com", "whatever"));
    }

    @Test
    void generateAndValidateToken_roundTripsToSameUser() {
        User user = register("alice@example.com", "pw");
        UserDetails details = authService.authenticate("alice@example.com", "pw");

        String token = authService.generateToken(details);
        assertFalse(token.isBlank());

        UserDetails validated = authService.validateToken(token);
        assertEquals("alice@example.com", validated.getUsername());
        assertEquals(user.getId(), ((RecipeUserDetails) validated).getId());
    }

    @Test
    void validateToken_tamperedToken_throws() {
        register("alice@example.com", "pw");
        String token = authService.generateToken(authService.authenticate("alice@example.com", "pw"));

        // Change a character in the middle of the signature. (The last character partly holds
        // base64 padding bits, so changing it doesn't always change the decoded signature)
        int i = token.lastIndexOf('.') + 10;
        char c = token.charAt(i);
        String tampered = token.substring(0, i) + (c == 'A' ? 'B' : 'A') + token.substring(i + 1);

        assertThrows(JwtException.class, () -> authService.validateToken(tampered));
    }

    @Test
    void validateToken_garbage_throws() {
        assertThrows(JwtException.class, () -> authService.validateToken("not-a-jwt"));
    }

    @Test
    void validateToken_forDeletedUser_throwsUsernameNotFound() {
        User user = register("alice@example.com", "pw");
        String token = authService.generateToken(authService.authenticate("alice@example.com", "pw"));

        userService.deleteUserById(user.getId());
        flushAndClear();

        assertThrows(UsernameNotFoundException.class, () -> authService.validateToken(token));
    }
}
