package com.example.authentication_system.clientmanager;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResetPasswordForm {

    @NotBlank(message = "This reset link is missing its token.")
    private String token;

    @NotBlank(message = "Choose a new password.")
    @Size(min = 12, max = 72, message = "Use 12 to 72 characters.")
    private String newPassword;

    @NotBlank(message = "Repeat the new password.")
    private String confirmPassword;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
