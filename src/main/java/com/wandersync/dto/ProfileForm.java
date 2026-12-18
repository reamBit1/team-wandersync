package com.wandersync.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfileForm {

    @NotBlank(message = "Display name is required.")
    @Size(max = 50, message = "Display name must be 50 characters or fewer.")
    private String displayName;

    public ProfileForm() { }
    public ProfileForm(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
}
