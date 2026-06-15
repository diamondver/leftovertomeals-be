package com.mkmk.leftovermeals.app.recommendation;

import com.mkmk.leftovermeals.core.controller.ActionMessage;
import com.mkmk.leftovermeals.core.controller.BaseController;
import com.mkmk.leftovermeals.app.recipe.Recipe;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.RequestScope;

import java.util.List;
import java.util.Map;

@RestController
@RequestScope
@RequestMapping("/api/users/{userId}/recommendations")
public class RecommendationController extends BaseController {

    private final RecommendationEngine recommendationEngine;

    public RecommendationController(RecommendationEngine recommendationEngine) {
        this.recommendationEngine = recommendationEngine;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getRecommendations(
            @PathVariable("userId") Integer userId,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "maxCookTimeSeconds", required = false) Integer maxCookTimeSeconds) {

        List<Recipe> recipes = recommendationEngine.filterByPreferences(userId, category, maxCookTimeSeconds);

        return this.data(recipes)
                .setAction(ActionMessage.SUCCESS)
                .sendResponse();
    }
}
