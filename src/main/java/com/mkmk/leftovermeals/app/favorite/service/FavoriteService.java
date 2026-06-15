package com.mkmk.leftovermeals.app.favorite.service;

import com.mkmk.leftovermeals.app.favorite.dto.FavoriteRequestPayload;
import com.mkmk.leftovermeals.app.favorite.entity.Favorite;
import com.mkmk.leftovermeals.app.favorite.repository.FavoriteRepository;
import com.mkmk.leftovermeals.core.service.BaseService;
import com.mkmk.leftovermeals.app.recipe.Recipe;
import com.mkmk.leftovermeals.app.recipe.RecipeRepository;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequestScope
public class FavoriteService extends BaseService<FavoriteRequestPayload> {
    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    /**
     * Internal stateful cache holders for processing pipeline execution steps,
     * maintaining symmetry with AuthenticationService's private mutations.
     */
    @Getter
    @Setter
    private Favorite favorite;

    @Getter
    @Setter
    private List<Recipe> userFavoriteRecipes;

    /**
     * Fetch user's bookmarked recipe details.
     * * @param userId Identity filter parameter matching current actor context
     *
     * @return List of fully mapped recipe entity models
     */
    public List<Recipe> getFavorites(Integer userId) {
        return this.loadRecipeIds(userId).populateRecipeEntities().getUserFavoriteRecipes();
    }

    /**
     * Add a recipe bookmark reference to user profile list tracking.
     *
     * @return The freshly persisted Favorite row tracking entity state
     */
    public Favorite addFavorite() {
        return this.validateNotAlreadyFavorited().verifyRecipeExists().saveFavorite().getFavorite();
    }

    /**
     * Delete an active user target favorite pairing out of persistence context.
     */
    public void removeFavorite() {
        this.validateFavoriteExists().executeDeletion();
    }

    // --- PIPELINE STEP METHODS ---

    private FavoriteService loadRecipeIds(Integer userId) {
        List<Integer> recipeIds = this.favoriteRepository.findFavoriteRecipeIdsByUserId(userId);
        this.setUserFavoriteRecipes(new ArrayList<>());

        // Temporarily caching internal matching payload records
        this.request().setTargetRecipeIds(recipeIds);
        return this;
    }

    private FavoriteService populateRecipeEntities() {
        List<Integer> recipeIds = this.request().getTargetRecipeIds();
        if (recipeIds != null) {
            for (Integer recipeId : recipeIds) {
                this.recipeRepository.findById(recipeId).ifPresent(this.userFavoriteRecipes::add);
            }
        }
        return this;
    }

    private FavoriteService validateNotAlreadyFavorited() {
        Integer userId = this.request().getFavoriteBody().getUserId();
        Integer recipeId = this.request().getFavoriteBody().getRecipeId();

        if (this.favoriteRepository.existsByUserIdAndRecipeId(userId, recipeId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recipe is already in user's favorites");
        }
        return this;
    }

    private FavoriteService verifyRecipeExists() {
        Integer recipeId = this.request().getFavoriteBody().getRecipeId();

        // Verifies record availability in repository tree
        this.recipeRepository.findById(recipeId).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recipe not found with ID: " + recipeId));
        return this;
    }

    private FavoriteService saveFavorite() {
        Favorite fav = new Favorite();
        fav.setUserId(this.request().getFavoriteBody().getUserId());
        fav.setRecipeId(this.request().getFavoriteBody().getRecipeId());

        // Note: Handled automatically by entity lifecycle hooks if using JPA Refactor
        fav.setAddedAt(LocalDateTime.now());

        this.setFavorite(this.favoriteRepository.save(fav));
        return this;
    }

    private FavoriteService validateFavoriteExists() {
        Integer userId = this.request().getFavoriteBody().getUserId();
        Integer recipeId = this.request().getFavoriteBody().getRecipeId();

        if (!this.favoriteRepository.existsByUserIdAndRecipeId(userId, recipeId))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recipe is not in user's favorites");

        return this;
    }

    private void executeDeletion() {
        Integer userId = this.request().getFavoriteBody().getUserId();
        Integer recipeId = this.request().getFavoriteBody().getRecipeId();

        this.favoriteRepository.deleteByUserIdAndRecipeId(userId, recipeId);
    }
}
