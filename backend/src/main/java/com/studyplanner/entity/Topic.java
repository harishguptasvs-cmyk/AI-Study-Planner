package com.studyplanner.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "topics")
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Column(name = "difficulty_weight", nullable = false)
    private double difficultyWeight = 1.0;

    @Column(name = "is_confident", nullable = false)
    private boolean isConfident = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    public Topic() {}

    public Topic(String name, double difficultyWeight, boolean isConfident, Subject subject) {
        this.name = name;
        this.difficultyWeight = difficultyWeight;
        this.isConfident = isConfident;
        this.subject = subject;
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

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }
}
