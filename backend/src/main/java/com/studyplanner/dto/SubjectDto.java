package com.studyplanner.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

public class SubjectDto {
    private Long id;

    @NotBlank(message = "Subject name is required")
    private String name;

    @Min(value = 1, message = "Difficulty must be at least 1")
    @Max(value = 5, message = "Difficulty cannot exceed 5")
    private int initialDifficulty = 3;

    @Valid
    private List<TopicDto> topics = new ArrayList<>();

    public SubjectDto() {}

    public SubjectDto(Long id, String name, int initialDifficulty, List<TopicDto> topics) {
        this.id = id;
        this.name = name;
        this.initialDifficulty = initialDifficulty;
        this.topics = topics;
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

    public int getInitialDifficulty() {
        return initialDifficulty;
    }

    public void setInitialDifficulty(int initialDifficulty) {
        this.initialDifficulty = initialDifficulty;
    }

    public List<TopicDto> getTopics() {
        return topics;
    }

    public void setTopics(List<TopicDto> topics) {
        this.topics = topics;
    }
}
