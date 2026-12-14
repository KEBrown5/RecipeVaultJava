package com.kbrown.RecipeVault.controllers;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.kbrown.RecipeVault.domain.dtos.exceptionDtos.ApiErrorResponseDto;
import com.kbrown.RecipeVault.exceptions.AuthException;
import com.kbrown.RecipeVault.exceptions.DuplicateIngredientException;
import com.kbrown.RecipeVault.exceptions.ImageStorageException;
import com.kbrown.RecipeVault.exceptions.IngredientNotFoundException;
import com.kbrown.RecipeVault.exceptions.RecipeNotFoundException;
import com.kbrown.RecipeVault.exceptions.StepNotFoundException;
import com.kbrown.RecipeVault.exceptions.TagException;
import com.kbrown.RecipeVault.exceptions.TagNotFoundException;
import com.kbrown.RecipeVault.exceptions.UserException;

@RestController 
@ControllerAdvice 
public class ErrorController {
    
    // For right now, this exception is very generic and the status codes might not accurately reflect
    // the issue. Shold be updated in the future
    @ExceptionHandler(UserException.class)
    public ResponseEntity<ApiErrorResponseDto> handleUserException(Exception ex) {
        ApiErrorResponseDto error = new ApiErrorResponseDto();
        error.setStatus(HttpStatus.BAD_REQUEST.value());
        error.setMessage(ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // Invalid image type, empty file, or failure saving it
    @ExceptionHandler(ImageStorageException.class)
    public ResponseEntity<ApiErrorResponseDto> handleImageStorageException(Exception ex) {
        ApiErrorResponseDto error = new ApiErrorResponseDto();
        error.setStatus(HttpStatus.BAD_REQUEST.value());
        error.setMessage(ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // Upload is larger than spring.servlet.multipart.max-file-size / max-request-size
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponseDto> handleMaxUploadSizeExceeded(Exception ex) {
        ApiErrorResponseDto error = new ApiErrorResponseDto();
        error.setStatus(HttpStatus.CONTENT_TOO_LARGE.value());
        error.setMessage("Image is too large (max 5MB)");
        return new ResponseEntity<>(error, HttpStatus.CONTENT_TOO_LARGE);
    }

    // Recipe, step or ingredient doesn't exist. For recipes, "belongs to another user"
    // gives the same 404, so the response doesn't reveal whether someone else's recipe exists
    @ExceptionHandler({RecipeNotFoundException.class, StepNotFoundException.class, IngredientNotFoundException.class,
        TagNotFoundException.class})
    public ResponseEntity<ApiErrorResponseDto> handleNotFoundException(Exception ex) {
        ApiErrorResponseDto error = new ApiErrorResponseDto();
        error.setStatus(HttpStatus.NOT_FOUND.value());
        error.setMessage(ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    // Blank or duplicate tag name. TagNotFoundException is a subclass, but the more specific
    // handler above wins for it
    @ExceptionHandler(TagException.class)
    public ResponseEntity<ApiErrorResponseDto> handleTagException(Exception ex) {
        ApiErrorResponseDto error = new ApiErrorResponseDto();
        error.setStatus(HttpStatus.BAD_REQUEST.value());
        error.setMessage(ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ApiErrorResponseDto> handleAuthException(Exception ex) {
        ApiErrorResponseDto error = new ApiErrorResponseDto();
        error.setStatus(HttpStatus.UNAUTHORIZED.value());
        error.setMessage(ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(DuplicateIngredientException.class)
    public ResponseEntity<ApiErrorResponseDto> handleDuplicateIngredientException(Exception ex) {
        ApiErrorResponseDto error = new ApiErrorResponseDto();
        error.setStatus(HttpStatus.CONFLICT.value());
        error.setMessage(ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponseDto> handleConflict(Exception ex) {
        ApiErrorResponseDto error = new ApiErrorResponseDto();
        error.setStatus(HttpStatus.CONFLICT.value());
        error.setMessage("Request conflicts with existing data");   // don't echo ex.getMessage(), it leaks SQL details
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
}
