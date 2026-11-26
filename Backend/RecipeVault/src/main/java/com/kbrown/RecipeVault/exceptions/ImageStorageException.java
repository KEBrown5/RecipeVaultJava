package com.kbrown.RecipeVault.exceptions;

// Thrown when an uploaded image is invalid or can't be saved/read
public class ImageStorageException extends RuntimeException {

    public ImageStorageException(String message) {
        super(message);
    }

    public ImageStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
