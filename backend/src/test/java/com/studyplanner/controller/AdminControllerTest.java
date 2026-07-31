package com.studyplanner.controller;

import com.studyplanner.config.JwtTokenProvider;
import com.studyplanner.entity.User;
import com.studyplanner.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    private String userToken;
    private String adminToken;

    @BeforeEach
    public void setup() {
        User regularUser = new User("regularuser", "password", "reg@example.com", "USER");
        userRepository.save(regularUser);
        userToken = "Bearer " + tokenProvider.generateToken("regularuser");

        User adminUser = new User("adminuser", "password", "admin@example.com", "ADMIN");
        userRepository.save(adminUser);
        adminToken = "Bearer " + tokenProvider.generateToken("adminuser");
    }

    @Test
    public void testGetAnalyticsAsAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/analytics")
                .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalActiveUsers").isNumber());
    }

    @Test
    public void testGetAnalyticsAsRegularUserForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/analytics")
                .header("Authorization", userToken))
                .andExpect(status().isForbidden());
    }
}
