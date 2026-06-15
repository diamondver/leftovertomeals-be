package com.mkmk.leftovermeals.app.recommendation;

import com.mkmk.leftovermeals.app.recipe.Recipe;
import java.util.List;

public interface RecommendationEngine {
    List<Recipe> getRecommendations(Integer userId);
    List<Recipe> filterByPreferences(Integer userId, String category, Integer maxCookTimeSeconds);
}
