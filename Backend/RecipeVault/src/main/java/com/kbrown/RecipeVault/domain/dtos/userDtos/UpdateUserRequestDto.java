package com.kbrown.RecipeVault.domain.dtos.userDtos;

import java.util.UUID;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UpdateUserRequestDto {

    public UpdateUserRequestDto() {

    }

    public UpdateUserRequestDto(@NotNull(message = "User id must be provided") UUID id,
            @NotBlank(message = "username must be provided") @Length(max = 50, message = "username cannot exceed 50 characters") String username,
            @NotBlank(message = "Email must be provided") @Length(max = 100, message = "Email cannot exceed 100 characters") String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    @NotNull(message = "User id must be provided")
    private UUID id;

    @NotBlank(message = "username must be provided")
    @Length(max = 50, message = "username cannot exceed 50 characters")
    private String username;

    @NotBlank(message = "Email must be provided")
    @Email
    @Length(max = 100, message = "Email cannot exceed 100 characters")
    private String email;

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
