package com.mkmk.leftovermeals.favorite;

import com.mkmk.leftovermeals.core.security.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class FavoriteControllerTest {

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
    public void testGetFavorites_Success() throws Exception {
        mockMvc.perform(get("/api/users/1/favorites")
                        .header("Authorization", authHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(200)))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id", is(1)))
                .andExpect(jsonPath("$.data[0].title", is("Tomato Chicken Stir-fry")));
    }

    @Test
    public void testAddAndRemoveFavorite_Success() throws Exception {
        // 1. Add recipe 2 to favorites
        mockMvc.perform(post("/api/users/1/favorites/2")
                        .header("Authorization", authHeader))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is(201)))
                .andExpect(jsonPath("$.data.recipeId", is(2)))
                .andExpect(jsonPath("$.data.userId", is(1)));

        // 2. Check favorites list
        mockMvc.perform(get("/api/users/1/favorites")
                        .header("Authorization", authHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[*].id", containsInAnyOrder(1, 2)));

        // 3. Try to add recipe 2 again (should fail)
        mockMvc.perform(post("/api/users/1/favorites/2")
                        .header("Authorization", authHeader))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("already in user's favorites")));

        // 4. Remove recipe 2 from favorites
        mockMvc.perform(delete("/api/users/1/favorites/2")
                        .header("Authorization", authHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(200)))
                .andExpect(jsonPath("$.message", is("Successfully deleted data")));

        // 5. Try to remove recipe 2 again (should fail)
        mockMvc.perform(delete("/api/users/1/favorites/2")
                        .header("Authorization", authHeader))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("not in user's favorites")));
    }

    @Test
    public void testAddFavorite_NonExistentRecipe() throws Exception {
        mockMvc.perform(post("/api/users/1/favorites/9999")
                        .header("Authorization", authHeader))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Recipe not found")));
    }
}
