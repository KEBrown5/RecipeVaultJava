package com.kbrown.RecipeVault.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.kbrown.RecipeVault.domain.dtos.exceptionDtos.ApiErrorResponseDto;
import com.kbrown.RecipeVault.exceptions.AuthException;
import com.kbrown.RecipeVault.exceptions.ImageStorageException;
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

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ApiErrorResponseDto> handleAuthException(Exception ex) {
        ApiErrorResponseDto error = new ApiErrorResponseDto();
        error.setStatus(HttpStatus.UNAUTHORIZED.value());
        error.setMessage(ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }
}
