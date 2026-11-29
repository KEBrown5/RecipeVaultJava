package com.kbrown.RecipeVault.exceptions;

// Thrown when an ingredient doesn't exist.
// ErrorController turns it into a 404
public class IngredientNotFoundException extends RuntimeException {
    public IngredientNotFoundException() {

    }

    public IngredientNotFoundException(String message) {
        super(message);
    }

    public IngredientNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public IngredientNotFoundException(Throwable cause) {
        super(cause);
    }
}
