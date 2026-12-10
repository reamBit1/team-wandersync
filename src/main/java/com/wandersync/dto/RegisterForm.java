package com.wandersync.dto;

import jakarta.validation.constraints.*;

public class RegisterForm {

    @NotBlank(message = "Display name is required.")
    @Size(max = 50, message = "Display name must be 50 characters or fewer.")
    private String displayName;

    @NotBlank(message = "Email is required.")
    @Email(message = "Enter a valid email address.")
    @Size(max = 254, message = "Email is too long.")
    private String email;

    // FR-13 weak-password rule: 8-72 chars (72 = bcrypt limit), at least one letter and one digit
    @NotBlank(message = "Password is required.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
             message = "Password must be 8-72 characters and contain at least one letter and one number.")
    private String password;

    @NotBlank(message = "Please confirm your password.")
    private String confirmPassword;

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
