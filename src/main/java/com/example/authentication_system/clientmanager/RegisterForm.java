package com.example.authentication_system.clientmanager;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Backing object for the hosted registration page. A normal bean (not a record) so Thymeleaf can bind it. */
public class RegisterForm {

    @NotBlank(message = "Choose a username.")
    @Size(min = 3, max = 50, message = "Use 3 to 50 characters.")
    @Pattern(regexp = "^[A-Za-z0-9._-]*$", message = "Letters, digits, dot, dash and underscore only.")
    private String username;

    @NotBlank(message = "Enter your email address.")
    @Email(message = "Enter a valid email address.")
    @Size(max = 254, message = "That email address is too long.")
    private String email;

    @NotBlank(message = "Choose a password.")
    @Size(min = 12, max = 72, message = "Use 12 to 72 characters.")
    private String password;

    @NotBlank(message = "Repeat the password.")
    private String confirmPassword;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
