package com.kbrown.RecipeVault.domain.dtos.userDtos;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class UpdateUserRequestDto {

    public UpdateUserRequestDto() {

    }

    public UpdateUserRequestDto(@NotBlank(message = "username must be provided") @Length(max = 25, message = "username cannot exceed 25 characters") String username,
            @NotBlank(message = "Email must be provided") @Email(message = "Invalid email format") @Length(max = 75, message = "Email cannot exceed 75 characters") String email) {
        this.username = username;
        this.email = email;
    }

    @NotBlank(message = "username must be provided")
    @Length(max = 25, message = "username cannot exceed 25 characters")
    private String username;

    @NotBlank(message = "Email must be provided")
    @Email(message = "Invalid email format")
    @Length(max = 75, message = "Email cannot exceed 75 characters")
    private String email;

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
