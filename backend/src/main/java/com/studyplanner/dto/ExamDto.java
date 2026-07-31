package com.studyplanner.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ExamDto {
    private Long id;

    @NotNull(message = "Exam date is required")
    private LocalDate examDate;

    @NotNull(message = "Subject ID is required")
    private Long subjectId;

    private String subjectName; // read-only context in response

    public ExamDto() {}

    public ExamDto(Long id, LocalDate examDate, Long subjectId, String subjectName) {
        this.id = id;
        this.examDate = examDate;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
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
