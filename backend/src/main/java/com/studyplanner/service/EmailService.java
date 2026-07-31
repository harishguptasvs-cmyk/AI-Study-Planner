package com.studyplanner.service;

import com.studyplanner.entity.StudyBlock;
import com.studyplanner.entity.User;
import com.studyplanner.repository.StudyBlockRepository;
import com.studyplanner.repository.UserRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final StudyBlockRepository studyBlockRepository;
    private final UserRepository userRepository;

    public EmailService(JavaMailSender mailSender,
                        StudyBlockRepository studyBlockRepository,
                        UserRepository userRepository) {
        this.mailSender = mailSender;
        this.studyBlockRepository = studyBlockRepository;
        this.userRepository = userRepository;
    }

    public void sendMorningSummary(User user, List<StudyBlock> todaysBlocks) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Your Morning Study Planner Summary - " + LocalDate.now());

        StringBuilder body = new StringBuilder();
        body.append("Hello ").append(user.getUsername()).append(",\n\n");
        body.append("Here is your study schedule for today (").append(LocalDate.now()).append("):\n\n");

        if (todaysBlocks.isEmpty()) {
            body.append("You have no study sessions scheduled for today! Enjoy your day off or configure new goals.");
        } else {
            for (StudyBlock block : todaysBlocks) {
                body.append("- ")
                    .append(block.getStartTime().toLocalTime()).append(" - ")
                    .append(block.getEndTime().toLocalTime()).append(" : ")
                    .append(block.getTitle())
                    .append(block.isReview() ? " [Review Session]" : "")
                    .append("\n");
            }
        }

        body.append("\n\nHappy learning!\nYour AI Study Planner team");
        message.setText(body.toString());

        try {
            mailSender.send(message);
        } catch (Exception e) {
            // Log warning, continue (for local testing environments without active mail server)
            System.err.println("Warning: Could not send mail: " + e.getMessage());
        }
    }

    // Cron job to run daily at 7:00 AM morning
    @Scheduled(cron = "0 0 7 * * ?")
    public void sendDailyMorningSummaries() {
        List<User> users = userRepository.findAll();
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        for (User user : users) {
            List<StudyBlock> todaysBlocks = studyBlockRepository.findByUserIdAndStartTimeBetween(user.getId(), startOfDay, endOfDay);
            sendMorningSummary(user, todaysBlocks);
        }
    }
}
