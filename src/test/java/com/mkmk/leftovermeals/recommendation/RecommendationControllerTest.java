package com.mkmk.leftovermeals.recommendation;

import com.mkmk.leftovermeals.core.security.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class RecommendationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtProvider jwtProvider;

    private String authHeader;

    @BeforeEach
    public void setUp() {
        authHeader = "Bearer " + jwtProvider.generateToken("test@example.com", 1);
    }

    @Test
    public void testGetRecommendations_Success() throws Exception {
        mockMvc.perform(get("/api/users/1/recommendations")
                        .header("Authorization", authHeader))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status", is(200)))
                .andExpect(jsonPath("$.message", is("Successfully retrieved data")))
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[0].id", is(1))) // Tomato Chicken Stir-fry
                .andExpect(jsonPath("$.data[0].matchPercentage", closeTo(80.0, 0.1)))
                .andExpect(jsonPath("$.data[1].id", is(3))) // Garlic Chicken
                .andExpect(jsonPath("$.data[1].matchPercentage", closeTo(66.66, 0.1)))
                .andExpect(jsonPath("$.data[2].id", is(2))) // Garlic Fried Rice
                .andExpect(jsonPath("$.data[2].matchPercentage", closeTo(50.0, 0.1)));
    }

    @Test
    public void testGetRecommendations_FilterByCategory() throws Exception {
        mockMvc.perform(get("/api/users/1/recommendations")
                        .param("category", "Meat")
                        .header("Authorization", authHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].title", containsString("Stir-fry")))
                .andExpect(jsonPath("$.data[1].title", containsString("Garlic Chicken")));
    }

    @Test
    public void testGetRecommendations_FilterByMaxCookTime() throws Exception {
        mockMvc.perform(get("/api/users/1/recommendations")
                        .param("maxCookTimeSeconds", "1100")
                        .header("Authorization", authHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[*].id", containsInAnyOrder(2, 3)));
    }
}
