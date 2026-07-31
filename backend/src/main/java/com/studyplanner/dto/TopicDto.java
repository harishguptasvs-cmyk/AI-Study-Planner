package com.studyplanner.dto;

import jakarta.validation.constraints.NotBlank;

public class TopicDto {
    private Long id;

    @NotBlank(message = "Topic name is required")
    private String name;

    private double difficultyWeight = 1.0;

    private boolean isConfident = false;

    public TopicDto() {}

    public TopicDto(Long id, String name, double difficultyWeight, boolean isConfident) {
        this.id = id;
        this.name = name;
        this.difficultyWeight = difficultyWeight;
        this.isConfident = isConfident;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getDifficultyWeight() {
        return difficultyWeight;
    }

    public void setDifficultyWeight(double difficultyWeight) {
        this.difficultyWeight = difficultyWeight;
    }

    public boolean isConfident() {
        return isConfident;
    }

    public void setConfident(boolean confident) {
        isConfident = confident;
    }
}
