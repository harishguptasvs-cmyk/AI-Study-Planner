package com.studyplanner.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class UserProfileDto {

    private String username;
    private String email;

    @Min(1)
    @Max(24)
    private int dailyStudyHours;

    private boolean darkMode;

    public UserProfileDto() {}

    public UserProfileDto(String username, String email, int dailyStudyHours, boolean darkMode) {
        this.username = username;
        this.email = email;
        this.dailyStudyHours = dailyStudyHours;
        this.darkMode = darkMode;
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

    public int getDailyStudyHours() {
        return dailyStudyHours;
    }

    public void setDailyStudyHours(int dailyStudyHours) {
        this.dailyStudyHours = dailyStudyHours;
    }

    public boolean isDarkMode() {
        return darkMode;
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
    }
}
