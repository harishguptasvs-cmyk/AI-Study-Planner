package com.studyplanner.service;

import com.studyplanner.dto.ScheduleGenerationResponse;
import com.studyplanner.dto.StudyBlockDto;
import com.studyplanner.entity.*;
import com.studyplanner.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class SchedulingServiceTest {

    @Autowired
    private SchedulingService schedulingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private UserExamRepository examRepository;

    @Autowired
    private StudyBlockRepository studyBlockRepository;

    private User user;
    private Subject subject;

    @BeforeEach
    public void setup() {
        user = new User("schedulerUser", "password", "scheduler@example.com", "USER");
        user.setDailyStudyHours(3); // 3 hours a day
        userRepository.save(user);

        subject = new Subject("Physics", 3, user);

        Topic t1 = new Topic("Thermodynamics", 1.0, false, subject);
        Topic t2 = new Topic("Electromagnetism", 1.0, false, subject);
        Topic t3 = new Topic("Quantum Mechanics", 1.0, false, subject);
        Topic t4 = new Topic("Optics", 1.0, false, subject);
        Topic t5 = new Topic("Acoustics", 1.0, false, subject);
        Topic t6 = new Topic("Astrophysics", 1.0, false, subject);
        Topic t7 = new Topic("Nuclear Physics", 1.0, false, subject);
        Topic t8 = new Topic("Relativity", 1.0, false, subject);
        Topic t9 = new Topic("Mechanics", 1.0, false, subject);
        Topic t10 = new Topic("Fluid Dynamics", 1.0, false, subject);
        subject.setTopics(Arrays.asList(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10));

        subjectRepository.save(subject);
    }

    @Test
    public void testGenerateSchedule() {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(4);

        ScheduleGenerationResponse response = schedulingService.generateSchedule(user, start, end);

        assertNotNull(response);
        // Verify we generated blocks
        assertFalse(response.getStudyBlocks().isEmpty());

        // Verify spaced repetition blocks are present (marked as isReview == true)
        boolean hasReview = response.getStudyBlocks().stream().anyMatch(StudyBlockDto::isReview);
        assertTrue(hasReview, "Should schedule review blocks 3 days after first study of Thermodynamics/Electromagnetism within timeline");
    }

    @Test
    public void testBurnoutDetection() {
        // Set user study hours to 10 (>8 hrs burnout threshold)
        user.setDailyStudyHours(10);
        userRepository.save(user);

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(1);

        ScheduleGenerationResponse response = schedulingService.generateSchedule(user, start, end);

        assertNotNull(response);
        assertTrue(response.isBurnoutWarning(), "Burnout should be detected when daily study hours > 8");
        assertFalse(response.getWarningDays().isEmpty(), "Warning days should capture the day of burnout");
    }

    @Test
    public void testBurnoutThresholdBoundary() {
        // Test exact boundary: 8 hours a day should NOT trigger a warning
        user.setDailyStudyHours(8);
        userRepository.save(user);

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(1);

        ScheduleGenerationResponse responseExact8 = schedulingService.generateSchedule(user, start, end);
        assertNotNull(responseExact8);
        assertFalse(responseExact8.isBurnoutWarning(), "Exactly 8 hours should NOT trigger a burnout warning");

        // Test boundary: 9 hours a day should trigger a warning
        user.setDailyStudyHours(9);
        userRepository.save(user);

        ScheduleGenerationResponse response9 = schedulingService.generateSchedule(user, start, end);
        assertNotNull(response9);
        assertTrue(response9.isBurnoutWarning(), "9 hours a day should trigger a burnout warning");
    }

    @Test
    public void testSpacedRepetitionDateMath() {
        user.setDailyStudyHours(1); // 1 hour so it schedules 1 topic today
        userRepository.save(user);

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(15); // Timeline long enough for 3, 7, 14 days intervals

        ScheduleGenerationResponse response = schedulingService.generateSchedule(user, start, end);
        assertNotNull(response);

        // Filter the generated study blocks for reviews
        java.util.List<StudyBlockDto> reviews = response.getStudyBlocks().stream()
                .filter(StudyBlockDto::isReview)
                .collect(Collectors.toList());

        // Verify we have reviews for interval +3, +7, +14
        boolean has3DaysReview = reviews.stream().anyMatch(b -> b.getStartTime().toLocalDate().equals(start.plusDays(3)));
        boolean has7DaysReview = reviews.stream().anyMatch(b -> b.getStartTime().toLocalDate().equals(start.plusDays(7)));
        boolean has14DaysReview = reviews.stream().anyMatch(b -> b.getStartTime().toLocalDate().equals(start.plusDays(14)));

        assertTrue(has3DaysReview, "Should have a review scheduled exactly 3 days after first study");
        assertTrue(has7DaysReview, "Should have a review scheduled exactly 7 days after first study");
        assertTrue(has14DaysReview, "Should have a review scheduled exactly 14 days after first study");
    }
}
