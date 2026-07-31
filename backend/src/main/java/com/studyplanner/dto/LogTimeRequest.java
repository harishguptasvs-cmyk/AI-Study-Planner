package com.studyplanner.dto;

import jakarta.validation.constraints.Min;

public class LogTimeRequest {

    @Min(value = 1, message = "Logged minutes must be at least 1")
    private int minutesLogged;

    public int getMinutesLogged() {
        return minutesLogged;
    }

    public void setMinutesLogged(int minutesLogged) {
        this.minutesLogged = minutesLogged;
    }
}
