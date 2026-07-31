package com.studyplanner.controller;

import com.studyplanner.entity.*;
import com.studyplanner.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PublicTimelineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private StudyBlockRepository studyBlockRepository;

    private User user;

    @BeforeEach
    public void setup() {
        user = new User("publicuser", "password", "public@example.com", "USER");
        userRepository.save(user);

        Subject subject = new Subject("Chemistry", 3, user);
        Topic topic = new Topic("Organic Compounds", 1.0, false, subject);
        subject.setTopics(Collections.singletonList(topic));
        subjectRepository.save(subject);

        StudyBlock block = new StudyBlock("Chemistry - Organic Compounds", LocalDateTime.now(), LocalDateTime.now().plusHours(1), user, topic);
        studyBlockRepository.save(block);
    }

    @Test
    public void testGetPublicTimeline() throws Exception {
        // Retrieve public timeline of user without Bearer token
        mockMvc.perform(get("/api/public/timeline/" + user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Chemistry - Organic Compounds"));
    }
}
