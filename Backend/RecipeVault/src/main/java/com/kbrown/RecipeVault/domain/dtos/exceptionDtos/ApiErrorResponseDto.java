package com.kbrown.RecipeVault.domain.dtos.exceptionDtos;

public class ApiErrorResponseDto {

    public ApiErrorResponseDto() {

    }

    public ApiErrorResponseDto(int status, String message) {
        this.status = status;
        this.message = message;
    }

    private int status;

    private String message;
    
    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    
    
}
