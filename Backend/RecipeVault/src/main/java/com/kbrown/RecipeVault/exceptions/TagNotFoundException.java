package com.kbrown.RecipeVault.exceptions;

// A tag ID that doesn't exist or belongs to another user
public class TagNotFoundException extends TagException {

    public TagNotFoundException(String message) {
        super(message);
    }
}
