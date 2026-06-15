package com.mkmk.leftovermeals.app.recipe.dto;

import com.mkmk.leftovermeals.app.recipe.Recipe;
import com.mkmk.leftovermeals.app.recipe.RecipeIngredient;
import lombok.Data;

@Data
public class RecipeRequestPayload {
    private String category;
    private String search;
    private Integer id;
    private Integer ingredientId;
    private Recipe recipe;
    private RecipeIngredient recipeIngredient;
}
