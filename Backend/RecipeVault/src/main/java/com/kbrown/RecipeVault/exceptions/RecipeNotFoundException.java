package com.kbrown.RecipeVault.exceptions;

// Thrown when a recipe doesn't exist, or doesn't belong to the current user.
// ErrorController turns it into a 404
public class RecipeNotFoundException extends RecipeException {
    public RecipeNotFoundException() {

    }

    public RecipeNotFoundException(String message) {
        super(message);
    }

    public RecipeNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public RecipeNotFoundException(Throwable cause) {
        super(cause);
    }
}
