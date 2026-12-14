package com.kbrown.RecipeVault.exceptions;

public class DuplicateIngredientException extends RecipeException {
    public DuplicateIngredientException() {
    }

    public DuplicateIngredientException(String message) {
        super(message);
    }

    public DuplicateIngredientException(String message, Throwable cause) {
        super(message, cause);
    }

    public DuplicateIngredientException(Throwable cause) {
        super(cause);
    }
}
