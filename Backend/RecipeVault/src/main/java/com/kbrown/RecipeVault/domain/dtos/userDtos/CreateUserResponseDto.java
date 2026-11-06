package com.kbrown.RecipeVault.domain.dtos.userDtos;

import java.util.UUID;

public class CreateUserResponseDto {

    public CreateUserResponseDto() {

    }

    public CreateUserResponseDto(UUID id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    UUID id;
    String username;
    String email;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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
