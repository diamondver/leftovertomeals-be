package com.mkmk.leftovermeals.app.recipe;

import com.mkmk.leftovermeals.core.model.Measurement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class RecipeIngredient extends Measurement {
    private Integer id;
    private Integer recipeId;
    private Integer ingredientId;
    private String ingredientName;
    private String ingredientCategory;
    private Boolean optional;
}
