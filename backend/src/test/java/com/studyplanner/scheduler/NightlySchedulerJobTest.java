package com.studyplanner.scheduler;

import com.studyplanner.entity.*;
import com.studyplanner.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class NightlySchedulerJobTest {

    @Autowired
    private NightlySchedulerJob nightlySchedulerJob;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private StudyBlockRepository studyBlockRepository;

    private Topic topic;
    private User user;

    @BeforeEach
    public void setup() {
        user = new User("schedulerTestUser", "password", "testsch@example.com", "USER");
        userRepository.save(user);

        Subject subject = new Subject("Biology", 3, user);
        topic = new Topic("Genetics", 1.0, false, subject);
        subject.setTopics(Collections.singletonList(topic));
        subjectRepository.save(subject);
    }

    @Test
    public void testRecalculateWeightsAndConfidence() {
        // Create 2 rated study sessions for Genetics topic with high ratings (5 and 4 stars, average 4.5)
        StudyBlock b1 = new StudyBlock("Biology - Genetics", LocalDateTime.now(), LocalDateTime.now().plusHours(1), user, topic);
        b1.setConfidenceRating(5);
        studyBlockRepository.save(b1);

        StudyBlock b2 = new StudyBlock("Biology - Genetics", LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(1), user, topic);
        b2.setConfidenceRating(4);
        studyBlockRepository.save(b2);

        // Run nightly job
        nightlySchedulerJob.recalculateWeightsAndConfidence();

        // Reload topic
        Topic updatedTopic = topicRepository.findById(topic.getId()).orElseThrow();

        // Average rating = 4.5, so weight should become 0.5 (reduced difficulty) and isConfident should be true
        assertEquals(0.5, updatedTopic.getDifficultyWeight(), 0.01);
        assertTrue(updatedTopic.isConfident());
    }
}
