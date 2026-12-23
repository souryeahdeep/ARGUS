package com.example.authentication_system.clientmanager;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ForgotPasswordForm {

    @NotBlank(message = "Enter your email address.")
    @Email(message = "Enter a valid email address.")
    @Size(max = 254, message = "That email address is too long.")
    private String email;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}