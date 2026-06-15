package com.mkmk.leftovermeals.app.recipe.service;

import com.mkmk.leftovermeals.app.recipe.Recipe;
import com.mkmk.leftovermeals.app.recipe.RecipeIngredient;
import com.mkmk.leftovermeals.app.recipe.RecipeRepository;
import com.mkmk.leftovermeals.app.recipe.dto.RecipeRequestPayload;
import com.mkmk.leftovermeals.core.service.BaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequestScope
public class RecipeService extends BaseService<RecipeRequestPayload> {

    @Autowired
    private RecipeRepository recipeRepository;

    public List<Recipe> getAllRecipes() {
        String category = this.request().getCategory();
        String search = this.request().getSearch();

        if (category != null && !category.isBlank() && search != null && !search.isBlank()) {
            return recipeRepository.findByCategoryAndTitleContainingIgnoreCase(category, search);
        } else if (category != null && !category.isBlank()) {
            return recipeRepository.findByCategory(category);
        } else if (search != null && !search.isBlank()) {
            return recipeRepository.findByTitleContainingIgnoreCase(search);
        } else {
            return recipeRepository.findAll();
        }
    }

    public Recipe getRecipeById() {
        Integer id = this.request().getId();
        return recipeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found with ID: " + id));
    }

    public Recipe createRecipe() {
        Recipe recipe = this.request().getRecipe();
        if (recipe == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recipe body is required");
        }
        return recipeRepository.save(recipe);
    }

    public Recipe updateRecipe() {
        Integer id = this.request().getId();
        Recipe requestRecipe = this.request().getRecipe();

        if (requestRecipe == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recipe body is required");
        }

        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found with ID: " + id));

        recipe.setTitle(requestRecipe.getTitle());
        recipe.setDescription(requestRecipe.getDescription());
        recipe.setCategory(requestRecipe.getCategory());
        recipe.setPrepTimeSeconds(requestRecipe.getPrepTimeSeconds());
        recipe.setCookTimeSeconds(requestRecipe.getCookTimeSeconds());
        recipe.setServings(requestRecipe.getServings());
        recipe.setInstructions(requestRecipe.getInstructions());

        return recipeRepository.save(recipe);
    }

    public void deleteRecipe() {
        Integer id = this.request().getId();
        recipeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found with ID: " + id));
        recipeRepository.deleteById(id);
    }

    public RecipeIngredient addIngredient() {
        Integer recipeId = this.request().getId();
        RecipeIngredient req = this.request().getRecipeIngredient();

        if (req == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingredient body is required");
        }

        recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found with ID: " + recipeId));

        req.setRecipeId(recipeId);
        return recipeRepository.saveIngredient(req);
    }

    public RecipeIngredient updateIngredient() {
        Integer recipeId = this.request().getId();
        Integer ingredientId = this.request().getIngredientId();
        RecipeIngredient req = this.request().getRecipeIngredient();

        if (req == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingredient body is required");
        }

        recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found with ID: " + recipeId));

        req.setId(ingredientId);
        req.setRecipeId(recipeId);
        return recipeRepository.saveIngredient(req);
    }

    public void removeIngredient() {
        Integer recipeId = this.request().getId();
        Integer ingredientId = this.request().getIngredientId();

        recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found with ID: " + recipeId));

        recipeRepository.deleteIngredient(ingredientId, recipeId);
    }
}
