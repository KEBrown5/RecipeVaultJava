package com.kbrown.RecipeVault.domain.dtos.userDtos;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;

public class UpdatePasswordRequestDto {

    public UpdatePasswordRequestDto() {

    }

    public UpdatePasswordRequestDto(@NotBlank(message = "Password cannot be empty") @Length(min = 8, max = 20, message = "Password must be between 8 and 20 characters") String password,
            @NotBlank(message = "confirmPassword cannot be empty") @Length(min = 8, max = 20, message = "confirmPassword must be between 8 and 20 characters") String confirmPassword) {

        this.password = password;
        this.confirmPassword = confirmPassword;
    }

    @NotBlank(message = "Password cannot be empty")
    @Length(min = 8, max = 20, message = "Password must be between 8 and 20 characters")
    private String password;

    @NotBlank(message = "confirmPassword cannot be empty")
    @Length(min = 8, max = 20, message = "confirmPassword must be between 8 and 20 characters")
    private String confirmPassword;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
