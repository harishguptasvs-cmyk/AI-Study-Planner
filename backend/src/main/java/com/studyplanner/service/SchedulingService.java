package com.studyplanner.service;

import com.studyplanner.dto.ScheduleGenerationResponse;
import com.studyplanner.dto.StudyBlockDto;
import com.studyplanner.entity.*;
import com.studyplanner.repository.SubjectRepository;
import com.studyplanner.repository.StudyBlockRepository;
import com.studyplanner.repository.UserExamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class SchedulingService {

    private final SubjectRepository subjectRepository;
    private final StudyBlockRepository studyBlockRepository;
    private final UserExamRepository examRepository;

    public SchedulingService(SubjectRepository subjectRepository,
                             StudyBlockRepository studyBlockRepository,
                             UserExamRepository examRepository) {
        this.subjectRepository = subjectRepository;
        this.studyBlockRepository = studyBlockRepository;
        this.examRepository = examRepository;
    }

    public ScheduleGenerationResponse generateSchedule(User user, LocalDate startDate, LocalDate endDate) {
        // Clear any future non-completed study blocks in this range to avoid double scheduling
        List<StudyBlock> existing = studyBlockRepository.findByUserIdAndStartTimeBetween(
                user.getId(), startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));

        // Only delete those blocks that have 0 logged minutes and null confidence rating (i.e. not yet started/rated)
        List<StudyBlock> toDelete = existing.stream()
                .filter(b -> b.getMinutesLogged() == 0 && b.getConfidenceRating() == null)
                .collect(Collectors.toList());
        studyBlockRepository.deleteAll(toDelete);

        List<Subject> subjects = subjectRepository.findByUserId(user.getId());
        if (subjects.isEmpty()) {
            return new ScheduleGenerationResponse(new ArrayList<>(), false, new ArrayList<>());
        }

        // Get exams to map subject priorities
        List<UserExam> exams = examRepository.findByUserId(user.getId());
        Map<Long, LocalDate> subjectExams = exams.stream()
                .collect(Collectors.toMap(e -> e.getSubject().getId(), UserExam::getExamDate, (a, b) -> a));

        // Flatten all topics and calculate their relative scheduling weight
        List<TopicWeight> topicWeights = new ArrayList<>();
        for (Subject sub : subjects) {
            LocalDate examDate = subjectExams.get(sub.getId());
            for (Topic topic : sub.getTopics()) {
                double baseWeight = sub.getInitialDifficulty() * topic.getDifficultyWeight();
                if (topic.isConfident()) {
                    baseWeight *= 0.5; // reduce weight since user is already confident
                }

                // If there is an exam, increase priority as exam date gets closer
                topicWeights.add(new TopicWeight(topic, baseWeight, examDate));
            }
        }

        if (topicWeights.isEmpty()) {
            return new ScheduleGenerationResponse(new ArrayList<>(), false, new ArrayList<>());
        }

        List<StudyBlock> scheduledBlocks = new ArrayList<>();
        int dailyHours = user.getDailyStudyHours();

        // Map keeping track of topic first study dates to insert spaced repetition blocks (3, 7, 14 days after)
        Map<Long, LocalDate> topicFirstStudyDate = new HashMap<>();

        // Loop over the timeline day-by-day
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            // Sort topics dynamically so we schedule high priority first
            final LocalDate currentDay = current;
            topicWeights.sort((a, b) -> Double.compare(b.getDynamicPriority(currentDay), a.getDynamicPriority(currentDay)));

            int scheduledTodayHours = 0;
            // Let's schedule starting at 9:00 AM
            LocalTime dailyStartTime = LocalTime.of(9, 0);

            // Attempt to schedule study sessions up to dailyHours
            for (TopicWeight tw : topicWeights) {
                if (scheduledTodayHours >= dailyHours) {
                    break;
                }

                Topic topic = tw.topic;
                // Schedule a 1-hour block
                LocalDateTime blockStart = LocalDateTime.of(current, dailyStartTime.plusHours(scheduledTodayHours));
                LocalDateTime blockEnd = blockStart.plusHours(1);

                StudyBlock block = new StudyBlock();
                block.setUser(user);
                block.setTopic(topic);
                block.setTitle(topic.getSubject().getName() + " - " + topic.getName());
                block.setStartTime(blockStart);
                block.setEndTime(blockEnd);
                block.setReview(false);

                StudyBlock savedBlock = studyBlockRepository.save(block);
                scheduledBlocks.add(savedBlock);

                // Spaced Repetition insertion logic:
                // Record the first time this topic is studied
                if (!topicFirstStudyDate.containsKey(topic.getId())) {
                    topicFirstStudyDate.put(topic.getId(), current);

                    // Auto-insert spaced repetition review sessions at 3, 7, and 14 days later
                    int[] reviewIntervals = {3, 7, 14};
                    for (int interval : reviewIntervals) {
                        LocalDate reviewDate = current.plusDays(interval);
                        if (!reviewDate.isAfter(endDate)) {
                            // Find a free hour slot on reviewDate. For simplicity, append after standard study slots or find room.
                            // Standard blocks start at 9:00, let's schedule review at 4:00 PM (16:00) so it doesn't collide
                            LocalDateTime rStart = LocalDateTime.of(reviewDate, LocalTime.of(16, 0));
                            LocalDateTime rEnd = rStart.plusHours(1);

                            StudyBlock reviewBlock = new StudyBlock();
                            reviewBlock.setUser(user);
                            reviewBlock.setTopic(topic);
                            reviewBlock.setTitle("[Review] " + topic.getSubject().getName() + " - " + topic.getName());
                            reviewBlock.setStartTime(rStart);
                            reviewBlock.setEndTime(rEnd);
                            reviewBlock.setReview(true);
                            reviewBlock.setOriginalBlock(savedBlock);

                            studyBlockRepository.save(reviewBlock);
                            // We will retrieve all saved blocks at the end to return complete schedule
                        }
                    }
                }

                scheduledTodayHours++;
            }

            current = current.plusDays(1);
        }

        // Fetch all generated blocks (both regular and spaced repetition review blocks) to construct the final response
        List<StudyBlock> allGenerated = studyBlockRepository.findByUserIdAndStartTimeBetween(
                user.getId(), startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));

        // Burnout detection & warning flags: flag days where scheduled study blocks exceed 8 hours
        Map<LocalDate, Long> dayBlockCounts = allGenerated.stream()
                .collect(Collectors.groupingBy(b -> b.getStartTime().toLocalDate(), Collectors.counting()));

        List<LocalDate> warningDays = dayBlockCounts.entrySet().stream()
                .filter(entry -> entry.getValue() > 8)
                .map(Map.Entry::getKey)
                .sorted()
                .collect(Collectors.toList());

        boolean burnoutWarning = !warningDays.isEmpty();

        List<StudyBlockDto> dtos = allGenerated.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return new ScheduleGenerationResponse(dtos, burnoutWarning, warningDays);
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

    private static class TopicWeight {
        Topic topic;
        double baseWeight;
        LocalDate examDate;

        TopicWeight(Topic topic, double baseWeight, LocalDate examDate) {
            this.topic = topic;
            this.baseWeight = baseWeight;
            this.examDate = examDate;
        }

        double getDynamicPriority(LocalDate currentDay) {
            if (examDate == null) {
                return baseWeight;
            }

            long daysUntilExam = java.time.temporal.ChronoUnit.DAYS.between(currentDay, examDate);
            if (daysUntilExam <= 0) {
                return baseWeight * 5.0; // Urgent! Exam is today or passed
            } else if (daysUntilExam <= 3) {
                return baseWeight * 3.0; // Very urgent
            } else if (daysUntilExam <= 7) {
                return baseWeight * 2.0; // Urgent
            } else if (daysUntilExam <= 14) {
                return baseWeight * 1.5;
            }

            return baseWeight;
        }
    }
}
