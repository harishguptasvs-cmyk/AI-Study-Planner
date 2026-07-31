package com.studyplanner.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScheduleGenerationResponse {
    private List<StudyBlockDto> studyBlocks = new ArrayList<>();
    private boolean burnoutWarning = false;
    private List<LocalDate> warningDays = new ArrayList<>();

    public ScheduleGenerationResponse() {}

    public ScheduleGenerationResponse(List<StudyBlockDto> studyBlocks, boolean burnoutWarning, List<LocalDate> warningDays) {
        this.studyBlocks = studyBlocks;
        this.burnoutWarning = burnoutWarning;
        this.warningDays = warningDays;
    }

    public List<StudyBlockDto> getStudyBlocks() {
        return studyBlocks;
    }

    public void setStudyBlocks(List<StudyBlockDto> studyBlocks) {
        this.studyBlocks = studyBlocks;
    }

    public boolean isBurnoutWarning() {
        return burnoutWarning;
    }

    public void setBurnoutWarning(boolean burnoutWarning) {
        this.burnoutWarning = burnoutWarning;
    }

    public List<LocalDate> getWarningDays() {
        return warningDays;
    }

    public void setWarningDays(List<LocalDate> warningDays) {
        this.warningDays = warningDays;
    }
}
