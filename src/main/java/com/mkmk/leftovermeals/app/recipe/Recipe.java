package com.mkmk.leftovermeals.app.recipe;

import com.mkmk.leftovermeals.app.pantry.PantryItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {
    private Integer id;
    private String title;
    private String description;
    private String instructions;
    private Integer prepTimeSeconds;
    private Integer cookTimeSeconds;
    private Integer servings;
    private String category;

    // List of recipe ingredients
    private List<RecipeIngredient> ingredients;

    // Match percentage (set dynamically during recommendation scoring)
    private Float matchPercentage;

    public String convertTimeToHumanReadable() {
        int totalSeconds = (prepTimeSeconds != null ? prepTimeSeconds : 0) + (cookTimeSeconds != null ? cookTimeSeconds : 0);
        if (totalSeconds <= 0) return "0 mins";
        int totalMinutes = totalSeconds / 60;
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        if (hours > 0) {
            if (minutes > 0) {
                return hours + " hr " + minutes + " mins";
            } else {
                return hours + " hr";
            }
        } else {
            return minutes + " mins";
        }
    }

    public float calculateAndSetMatchPercentage(List<PantryItem> userPantry) {
        if (ingredients == null || ingredients.isEmpty()) {
            this.matchPercentage = 100.0f;
            return 100.0f;
        }

        // Count non-optional ingredients
        long requiredCount = ingredients.stream()
                .filter(ri -> ri.getOptional() == null || !ri.getOptional())
                .count();

        if (requiredCount == 0) {
            this.matchPercentage = 100.0f;
            return 100.0f;
        }

        // Count matched ingredients from pantry
        long matchedCount = ingredients.stream()
                .filter(ri -> ri.getOptional() == null || !ri.getOptional())
                .filter(ri -> userPantry.stream().anyMatch(pi -> pi.getIngredientId().equals(ri.getIngredientId())))
                .count();

        float percentage = ((float) matchedCount / requiredCount) * 100.0f;
        this.matchPercentage = percentage;
        return percentage;
    }
}
