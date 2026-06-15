package com.mkmk.leftovermeals.app.recipe.controller;

import com.mkmk.leftovermeals.app.recipe.Recipe;
import com.mkmk.leftovermeals.app.recipe.RecipeIngredient;
import com.mkmk.leftovermeals.app.recipe.dto.RecipeRequestPayload;
import com.mkmk.leftovermeals.app.recipe.service.RecipeService;
import com.mkmk.leftovermeals.core.controller.ActionMessage;
import com.mkmk.leftovermeals.core.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController extends BaseController {

    @Autowired
    private RecipeService recipeService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRecipes(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        RecipeRequestPayload payload = new RecipeRequestPayload();
        payload.setCategory(category);
        payload.setSearch(search);
        this.recipeService.request(payload);
        return this.data(recipeService.getAllRecipes()).sendResponse();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRecipeById(@PathVariable Integer id) {
        RecipeRequestPayload payload = new RecipeRequestPayload();
        payload.setId(id);
        this.recipeService.request(payload);
        return this.data(recipeService.getRecipeById()).sendResponse();
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createRecipe(@RequestBody Recipe request) {
        RecipeRequestPayload payload = new RecipeRequestPayload();
        payload.setRecipe(request);
        this.recipeService.request(payload);
        return this.data(recipeService.createRecipe())
                .setAction(ActionMessage.CREATED)
                .sendResponse();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRecipe(
            @PathVariable Integer id,
            @RequestBody Recipe request) {
        RecipeRequestPayload payload = new RecipeRequestPayload();
        payload.setId(id);
        payload.setRecipe(request);
        this.recipeService.request(payload);
        return this.data(recipeService.updateRecipe()).sendResponse();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRecipe(@PathVariable Integer id) {
        RecipeRequestPayload payload = new RecipeRequestPayload();
        payload.setId(id);
        this.recipeService.request(payload);
        recipeService.deleteRecipe();
        return this.data(null)
                .setAction(ActionMessage.DELETED)
                .sendResponse();
    }

    @PostMapping("/{id}/ingredients")
    public ResponseEntity<Map<String, Object>> addIngredient(
            @PathVariable Integer id,
            @RequestBody RecipeIngredient req) {
        RecipeRequestPayload payload = new RecipeRequestPayload();
        payload.setId(id);
        payload.setRecipeIngredient(req);
        this.recipeService.request(payload);
        return this.data(recipeService.addIngredient())
                .setAction(ActionMessage.CREATED)
                .sendResponse();
    }

    @PutMapping("/{id}/ingredients/{ingredientId}")
    public ResponseEntity<Map<String, Object>> updateIngredient(
            @PathVariable Integer id,
            @PathVariable Integer ingredientId,
            @RequestBody RecipeIngredient req) {
        RecipeRequestPayload payload = new RecipeRequestPayload();
        payload.setId(id);
        payload.setIngredientId(ingredientId);
        payload.setRecipeIngredient(req);
        this.recipeService.request(payload);
        return this.data(recipeService.updateIngredient()).sendResponse();
    }

    @DeleteMapping("/{id}/ingredients/{ingredientId}")
    public ResponseEntity<Map<String, Object>> removeIngredient(
            @PathVariable Integer id,
            @PathVariable Integer ingredientId) {
        RecipeRequestPayload payload = new RecipeRequestPayload();
        payload.setId(id);
        payload.setIngredientId(ingredientId);
        this.recipeService.request(payload);
        recipeService.removeIngredient();
        return this.data(null)
                .setAction(ActionMessage.DELETED)
                .sendResponse();
    }
}
