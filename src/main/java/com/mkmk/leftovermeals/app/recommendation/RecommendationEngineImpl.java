package com.mkmk.leftovermeals.app.recommendation;

import com.mkmk.leftovermeals.app.pantry.PantryItem;
import com.mkmk.leftovermeals.app.pantry.PantryItemRepository;
import com.mkmk.leftovermeals.app.recipe.Recipe;
import com.mkmk.leftovermeals.app.recipe.RecipeRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecommendationEngineImpl implements RecommendationEngine {

    private final PantryItemRepository pantryItemRepository;
    private final RecipeRepository recipeRepository;

    public RecommendationEngineImpl(PantryItemRepository pantryItemRepository, RecipeRepository recipeRepository) {
        this.pantryItemRepository = pantryItemRepository;
        this.recipeRepository = recipeRepository;
    }

    @Override
    public List<Recipe> getRecommendations(Integer userId) {
        // 1. Fetch user's pantry items
        List<PantryItem> pantryItems = pantryItemRepository.findByUserId(userId);

        // 2. Fetch all recipes
        List<Recipe> recipes = recipeRepository.findAll();

        // 3. Calculate match score/percentage for each recipe
        for (Recipe recipe : recipes) {
            calculateMatchScore(recipe, pantryItems);
        }

        // 4. Sort recipes by match percentage (descending) and then title (ascending)
        return recipes.stream()
                .filter(r -> r.getMatchPercentage() > 0.0f) // Only recommend if there is some matching ingredient
                .sorted(Comparator.comparing(Recipe::getMatchPercentage).reversed()
                        .thenComparing(Recipe::getTitle))
                .collect(Collectors.toList());
    }

    @Override
    public List<Recipe> filterByPreferences(Integer userId, String category, Integer maxCookTimeSeconds) {
        List<Recipe> recommendations = getRecommendations(userId);

        return recommendations.stream()
                .filter(recipe -> {
                    // Filter by ingredient category if specified
                    if (category != null && !category.trim().isEmpty()) {
                        boolean hasMatchingCategory = recipe.getIngredients().stream()
                                .anyMatch(ri -> ri.getIngredientCategory() != null &&
                                                ri.getIngredientCategory().equalsIgnoreCase(category.trim()));
                        if (!hasMatchingCategory) {
                            return false;
                        }
                    }
                    // Filter by max cook time (cook time + prep time) if specified
                    if (maxCookTimeSeconds != null) {
                        int totalTime = (recipe.getPrepTimeSeconds() != null ? recipe.getPrepTimeSeconds() : 0) +
                                         (recipe.getCookTimeSeconds() != null ? recipe.getCookTimeSeconds() : 0);
                        if (totalTime > maxCookTimeSeconds) {
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    private float calculateMatchScore(Recipe recipe, List<PantryItem> pantryItems) {
        return recipe.calculateAndSetMatchPercentage(pantryItems);
    }
}
