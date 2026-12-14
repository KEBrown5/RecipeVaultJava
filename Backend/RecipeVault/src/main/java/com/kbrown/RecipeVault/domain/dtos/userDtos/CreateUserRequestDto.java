package com.kbrown.RecipeVault.domain.dtos.userDtos;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class CreateUserRequestDto {

    public CreateUserRequestDto() {
    }

    public CreateUserRequestDto(String username, String email, String password, String passwordConfirm) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.passwordConfirm = passwordConfirm;
    }

    @NotBlank(message = "username cannot be null")
    @Length(max = 25, message = "username cannot exceed 25 characters")
    public String username;

    @NotBlank(message = "Email cannot be null")
    @Email(message = "Invalid email format")
    @Length(max = 75, message = "Email cannot exceed 75 characters")
    public String email;

    @NotBlank (message = "Password cannot be null")
    @Length(max = 20, message = "Password cannot exceed 20 characters")
    @Length(min = 8, message = "Password must contain at least 8 characters")
    public String password;

    @NotBlank (message = "Password cannot be null")
    @Length(max = 20, message = "Password cannot exceed 20 characters")
    @Length(min = 8, message = "Password must contain at least 8 characters")
    public String passwordConfirm;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordConfirm() {
        return passwordConfirm;
    }

    public void setPasswordConfirm(String passwordConfirm) {
        this.passwordConfirm = passwordConfirm;
    }
}
