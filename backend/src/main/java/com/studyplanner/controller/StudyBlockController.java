package com.studyplanner.controller;

import com.studyplanner.dto.*;
import com.studyplanner.entity.StudyBlock;
import com.studyplanner.entity.User;
import com.studyplanner.repository.StudyBlockRepository;
import com.studyplanner.service.SchedulingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/study-blocks")
public class StudyBlockController {

    private final SchedulingService schedulingService;
    private final StudyBlockRepository studyBlockRepository;

    public StudyBlockController(SchedulingService schedulingService,
                                StudyBlockRepository studyBlockRepository) {
        this.schedulingService = schedulingService;
        this.studyBlockRepository = studyBlockRepository;
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<StudyBlockDto>> getUpcomingBlocks(@AuthenticationPrincipal User principal) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowEnd = now.plusMinutes(15);

        List<StudyBlock> blocks = studyBlockRepository.findByUserId(principal.getId());
        List<StudyBlockDto> upcoming = blocks.stream()
                .filter(b -> b.getStartTime().isAfter(now) && b.getStartTime().isBefore(windowEnd))
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(upcoming);
    }

    @GetMapping("/export/ics")
    public ResponseEntity<String> exportIcs(@AuthenticationPrincipal User principal) {
        List<StudyBlock> blocks = studyBlockRepository.findByUserId(principal.getId());

        StringBuilder ics = new StringBuilder();
        ics.append("BEGIN:VCALENDAR\n")
           .append("VERSION:2.0\n")
           .append("PRODID:-//AI Study Planner//NONSGML v1.0//EN\n");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

        for (StudyBlock b : blocks) {
            ics.append("BEGIN:VEVENT\n")
               .append("UID:").append(b.getId()).append("@aistudyplanner.com\n")
               .append("DTSTART:").append(b.getStartTime().format(formatter)).append("\n")
               .append("DTEND:").append(b.getEndTime().format(formatter)).append("\n")
               .append("SUMMARY:").append(b.getTitle()).append("\n")
               .append("END:VEVENT\n");
        }

        ics.append("END:VCALENDAR\n");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"study_schedule.ics\"")
                .contentType(MediaType.parseMediaType("text/calendar"))
                .body(ics.toString());
    }

    @PostMapping("/generate")
    public ResponseEntity<ScheduleGenerationResponse> generateSchedule(@AuthenticationPrincipal User principal,
                                                                       @Valid @RequestBody ScheduleGenerationRequest request) {
        ScheduleGenerationResponse response = schedulingService.generateSchedule(principal, request.getStartDate(), request.getEndDate());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<StudyBlockDto>> getAllStudyBlocks(@AuthenticationPrincipal User principal) {
        List<StudyBlock> blocks = studyBlockRepository.findByUserId(principal.getId());
        List<StudyBlockDto> dtos = blocks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudyBlockDto> updateStudyBlock(@AuthenticationPrincipal User principal,
                                                         @PathVariable Long id,
                                                         @Valid @RequestBody StudyBlockUpdateRequest request) {
        StudyBlock block = studyBlockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Study block not found"));

        if (!block.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        block.setStartTime(request.getStartTime());
        block.setEndTime(request.getEndTime());

        StudyBlock saved = studyBlockRepository.save(block);
        return ResponseEntity.ok(convertToDto(saved));
    }

    @PatchMapping("/{id}/log-time")
    public ResponseEntity<StudyBlockDto> logTime(@AuthenticationPrincipal User principal,
                                                 @PathVariable Long id,
                                                 @Valid @RequestBody LogTimeRequest request) {
        StudyBlock block = studyBlockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Study block not found"));

        if (!block.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        block.setMinutesLogged(block.getMinutesLogged() + request.getMinutesLogged());
        StudyBlock saved = studyBlockRepository.save(block);

        return ResponseEntity.ok(convertToDto(saved));
    }

    @PatchMapping("/{id}/rate")
    public ResponseEntity<StudyBlockDto> rateSession(@AuthenticationPrincipal User principal,
                                                     @PathVariable Long id,
                                                     @Valid @RequestBody RateSessionRequest request) {
        StudyBlock block = studyBlockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Study block not found"));

        if (!block.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        block.setConfidenceRating(request.getConfidenceRating());
        StudyBlock saved = studyBlockRepository.save(block);

        return ResponseEntity.ok(convertToDto(saved));
    }

    private StudyBlockDto convertToDto(StudyBlock b) {
        return new StudyBlockDto(
                b.getId(),
                b.getTitle(),
                b.getStartTime(),
                b.getEndTime(),
                b.getMinutesLogged(),
                b.getConfidenceRating(),
                b.isReview(),
                b.getTopic().getId(),
                b.getTopic().getName(),
                b.getTopic().getSubject().getId(),
                b.getTopic().getSubject().getName()
        );
    }
}
