package com.studyplanner.controller;

import com.studyplanner.dto.AdminAnalyticsDto;
import com.studyplanner.entity.StudyBlock;
import com.studyplanner.entity.User;
import com.studyplanner.repository.StudyBlockRepository;
import com.studyplanner.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final StudyBlockRepository studyBlockRepository;

    public AdminController(UserRepository userRepository, StudyBlockRepository studyBlockRepository) {
        this.userRepository = userRepository;
        this.studyBlockRepository = studyBlockRepository;
    }

    @GetMapping("/analytics")
    public ResponseEntity<AdminAnalyticsDto> getAdminAnalytics() {
        List<User> users = userRepository.findAll();
        long totalUsers = users.size();

        double avgStudyHours = users.stream()
                .mapToInt(User::getDailyStudyHours)
                .average()
                .orElse(0.0);

        List<StudyBlock> blocks = studyBlockRepository.findAll();
        long totalMinutesLogged = blocks.stream()
                .mapToLong(StudyBlock::getMinutesLogged)
                .sum();

        double avgMinutesLogged = totalUsers == 0 ? 0.0 : (double) totalMinutesLogged / totalUsers;

        AdminAnalyticsDto analytics = new AdminAnalyticsDto(totalUsers, avgStudyHours, avgMinutesLogged);
        return ResponseEntity.ok(analytics);
    }
}
