package com.kbrown.RecipeVault.domain.dtos.userDtos;

import java.util.UUID;

// Shallow user DTO
public class UserSummaryDto {
    
    public UserSummaryDto() {

    }

    public UserSummaryDto(String username, String email, UUID userId) {
        this.userId = userId;
        this.username = username;
        this.email = email;
    }

    private UUID userId;
    private String username;
    private String email;
    
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    
}
