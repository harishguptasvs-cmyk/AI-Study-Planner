package com.studyplanner.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class RateSessionRequest {

    @NotNull(message = "Confidence rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating cannot exceed 5")
    private Integer confidenceRating;

    public Integer getConfidenceRating() {
        return confidenceRating;
    }

    public void setConfidenceRating(Integer confidenceRating) {
        this.confidenceRating = confidenceRating;
    }
}
