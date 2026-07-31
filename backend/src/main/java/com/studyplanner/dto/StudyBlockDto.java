package com.studyplanner.dto;

import java.time.LocalDateTime;

public class StudyBlockDto {
    private Long id;
    private String title;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int minutesLogged;
    private Integer confidenceRating;
    private boolean isReview;
    private Long topicId;
    private String topicName;
    private Long subjectId;
    private String subjectName;

    public StudyBlockDto() {}

    public StudyBlockDto(Long id, String title, LocalDateTime startTime, LocalDateTime endTime,
                         int minutesLogged, Integer confidenceRating, boolean isReview,
                         Long topicId, String topicName, Long subjectId, String subjectName) {
        this.id = id;
        this.title = title;
        this.startTime = startTime;
        this.endTime = endTime;
        this.minutesLogged = minutesLogged;
        this.confidenceRating = confidenceRating;
        this.isReview = isReview;
        this.topicId = topicId;
        this.topicName = topicName;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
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

    public Long getTopicId() {
        return topicId;
    }

    public void setTopicId(Long topicId) {
        this.topicId = topicId;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }
}
