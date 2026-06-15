package com.mkmk.leftovermeals.app.favorite.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FavoriteBody {
    @NotNull(message = "User ID is required")
    private Integer userId;

    @NotNull(message = "Recipe ID is required")
    private Integer recipeId;
}
