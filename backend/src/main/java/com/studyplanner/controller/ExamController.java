package com.studyplanner.controller;

import com.studyplanner.dto.ExamDto;
import com.studyplanner.entity.Subject;
import com.studyplanner.entity.UserExam;
import com.studyplanner.entity.User;
import com.studyplanner.repository.SubjectRepository;
import com.studyplanner.repository.UserExamRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final UserExamRepository examRepository;
    private final SubjectRepository subjectRepository;

    public ExamController(UserExamRepository examRepository, SubjectRepository subjectRepository) {
        this.examRepository = examRepository;
        this.subjectRepository = subjectRepository;
    }

    @GetMapping
    public ResponseEntity<List<ExamDto>> getAllExams(@AuthenticationPrincipal User principal) {
        List<UserExam> exams = examRepository.findByUserId(principal.getId());
        List<ExamDto> dtos = exams.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExamDto> getExamById(@AuthenticationPrincipal User principal, @PathVariable Long id) {
        UserExam exam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        if (!exam.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(convertToDto(exam));
    }

    @PostMapping
    public ResponseEntity<ExamDto> createExam(@AuthenticationPrincipal User principal, @Valid @RequestBody ExamDto dto) {
        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        if (!subject.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        UserExam exam = new UserExam(dto.getExamDate(), principal, subject);
        UserExam saved = examRepository.save(exam);

        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExamDto> updateExam(@AuthenticationPrincipal User principal,
                                             @PathVariable Long id,
                                             @Valid @RequestBody ExamDto dto) {
        UserExam exam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        if (!exam.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        if (!subject.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        exam.setExamDate(dto.getExamDate());
        exam.setSubject(subject);

        UserExam saved = examRepository.save(exam);
        return ResponseEntity.ok(convertToDto(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExam(@AuthenticationPrincipal User principal, @PathVariable Long id) {
        UserExam exam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        if (!exam.getUser().getId().equals(principal.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        examRepository.delete(exam);
        return ResponseEntity.noContent().build();
    }

    private ExamDto convertToDto(UserExam exam) {
        return new ExamDto(
                exam.getId(),
                exam.getExamDate(),
                exam.getSubject().getId(),
                exam.getSubject().getName()
        );
    }
}
