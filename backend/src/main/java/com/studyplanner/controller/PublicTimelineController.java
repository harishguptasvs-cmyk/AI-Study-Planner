package com.studyplanner.controller;

import com.studyplanner.dto.StudyBlockDto;
import com.studyplanner.entity.StudyBlock;
import com.studyplanner.repository.StudyBlockRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public/timeline")
public class PublicTimelineController {

    private final StudyBlockRepository studyBlockRepository;

    public PublicTimelineController(StudyBlockRepository studyBlockRepository) {
        this.studyBlockRepository = studyBlockRepository;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<StudyBlockDto>> getPublicTimeline(@PathVariable Long userId) {
        List<StudyBlock> blocks = studyBlockRepository.findByUserId(userId);
        List<StudyBlockDto> dtos = blocks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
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
