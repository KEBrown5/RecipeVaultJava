package com.kbrown.RecipeVault.exceptions;

// Thrown when a step doesn't exist on the given recipe.
// ErrorController turns it into a 404
public class StepNotFoundException extends RecipeException {
    public StepNotFoundException() {

    }

    public StepNotFoundException(String message) {
        super(message);
    }

    public StepNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public StepNotFoundException(Throwable cause) {
        super(cause);
    }
}
