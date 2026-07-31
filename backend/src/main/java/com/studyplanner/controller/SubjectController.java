package com.studyplanner.controller;

import com.studyplanner.dto.SubjectDto;
import com.studyplanner.dto.TopicDto;
import com.studyplanner.entity.Subject;
import com.studyplanner.entity.Topic;
import com.studyplanner.entity.User;
import com.studyplanner.repository.SubjectRepository;
import com.studyplanner.repository.TopicRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private final SubjectRepository subjectRepository;
    private final TopicRepository topicRepository;

    public SubjectController(SubjectRepository subjectRepository, TopicRepository topicRepository) {
        this.subjectRepository = subjectRepository;
        this.topicRepository = topicRepository;
    }

    @GetMapping
    public ResponseEntity<List<SubjectDto>> getAllSubjects(@AuthenticationPrincipal User principal) {
        List<Subject> subjects = subjectRepository.findByUserId(principal.getId());
        List<SubjectDto> dtos = subjects.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubjectDto> getSubjectById(@AuthenticationPrincipal User principal, @PathVariable Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        if (!subject.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(convertToDto(subject));
    }

    @PostMapping
    public ResponseEntity<SubjectDto> createSubject(@AuthenticationPrincipal User principal, @Valid @RequestBody SubjectDto dto) {
        Subject subject = new Subject();
        subject.setName(dto.getName());
        subject.setInitialDifficulty(dto.getInitialDifficulty());
        subject.setUser(principal);

        if (dto.getTopics() != null) {
            for (TopicDto tDto : dto.getTopics()) {
                Topic topic = new Topic();
                topic.setName(tDto.getName());
                topic.setDifficultyWeight(tDto.getDifficultyWeight());
                topic.setConfident(tDto.isConfident());
                topic.setSubject(subject);
                subject.getTopics().add(topic);
            }
        }

        Subject saved = subjectRepository.save(subject);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubjectDto> updateSubject(@AuthenticationPrincipal User principal,
                                                   @PathVariable Long id,
                                                   @Valid @RequestBody SubjectDto dto) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        if (!subject.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        subject.setName(dto.getName());
        subject.setInitialDifficulty(dto.getInitialDifficulty());

        // Simple sync for topics list
        subject.getTopics().clear();
        if (dto.getTopics() != null) {
            for (TopicDto tDto : dto.getTopics()) {
                Topic topic = new Topic();
                topic.setName(tDto.getName());
                topic.setDifficultyWeight(tDto.getDifficultyWeight());
                topic.setConfident(tDto.isConfident());
                topic.setSubject(subject);
                subject.getTopics().add(topic);
            }
        }

        Subject saved = subjectRepository.save(subject);
        return ResponseEntity.ok(convertToDto(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(@AuthenticationPrincipal User principal, @PathVariable Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        if (!subject.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        subjectRepository.delete(subject);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/topics/{topicId}/confidence")
    public ResponseEntity<TopicDto> updateTopicConfidence(@AuthenticationPrincipal User principal,
                                                           @PathVariable Long topicId,
                                                           @RequestParam boolean isConfident) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new RuntimeException("Topic not found"));

        if (!topic.getSubject().getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        topic.setConfident(isConfident);
        Topic saved = topicRepository.save(topic);

        return ResponseEntity.ok(new TopicDto(saved.getId(), saved.getName(), saved.getDifficultyWeight(), saved.isConfident()));
    }

    private SubjectDto convertToDto(Subject subject) {
        List<TopicDto> topicDtos = subject.getTopics().stream()
                .map(t -> new TopicDto(t.getId(), t.getName(), t.getDifficultyWeight(), t.isConfident()))
                .collect(Collectors.toList());

        return new SubjectDto(subject.getId(), subject.getName(), subject.getInitialDifficulty(), topicDtos);
    }
}
