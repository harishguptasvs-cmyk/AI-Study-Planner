package com.studyplanner.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "study_blocks")
public class StudyBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @NotNull
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @NotNull
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "minutes_logged")
    private int minutesLogged = 0;

    @Column(name = "confidence_rating")
    private Integer confidenceRating; // null means not yet rated, or 1 to 5 stars

    @Column(name = "is_review", nullable = false)
    private boolean isReview = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_block_id")
    private StudyBlock originalBlock; // for Spaced Repetition blocks tracking their root block

    public StudyBlock() {}

    public StudyBlock(String title, LocalDateTime startTime, LocalDateTime endTime, User user, Topic topic) {
        this.title = title;
        this.startTime = startTime;
        this.endTime = endTime;
        this.user = user;
        this.topic = topic;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public int getMinutesLogged() {
        return minutesLogged;
    }

    public void setMinutesLogged(int minutesLogged) {
        this.minutesLogged = minutesLogged;
    }

    public Integer getConfidenceRating() {
        return confidenceRating;
    }

    public void setConfidenceRating(Integer confidenceRating) {
        this.confidenceRating = confidenceRating;
    }

    public boolean isReview() {
        return isReview;
    }

    public void setReview(boolean review) {
        isReview = review;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Topic getTopic() {
        return topic;
    }

    public void setTopic(Topic topic) {
        this.topic = topic;
    }

    public StudyBlock getOriginalBlock() {
        return originalBlock;
    }

    public void setOriginalBlock(StudyBlock originalBlock) {
        this.originalBlock = originalBlock;
    }
}
