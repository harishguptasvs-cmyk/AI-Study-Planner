package com.studyplanner.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyplanner.config.JwtTokenProvider;
import com.studyplanner.dto.SubjectDto;
import com.studyplanner.dto.TopicDto;
import com.studyplanner.entity.User;
import com.studyplanner.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class SubjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;
    private User testUser;

    @BeforeEach
    public void setup() {
        testUser = new User("subjectuser", "hashedpassword", "subjectuser@example.com", "USER");
        userRepository.save(testUser);
        token = "Bearer " + tokenProvider.generateToken("subjectuser");
    }

    @Test
    public void testCreateAndGetSubject() throws Exception {
        SubjectDto subjectDto = new SubjectDto();
        subjectDto.setName("Calculus");
        subjectDto.setInitialDifficulty(4);

        TopicDto topic = new TopicDto();
        topic.setName("Limits");
        topic.setDifficultyWeight(1.5);
        topic.setConfident(false);
        subjectDto.setTopics(Collections.singletonList(topic));

        // Create
        mockMvc.perform(post("/api/subjects")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(subjectDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Calculus"))
                .andExpect(jsonPath("$.initialDifficulty").value(4))
                .andExpect(jsonPath("$.topics[0].name").value("Limits"));

        // Get all
        mockMvc.perform(get("/api/subjects")
                .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Calculus"));
    }
}
