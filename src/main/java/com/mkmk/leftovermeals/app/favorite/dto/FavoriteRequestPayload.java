package com.mkmk.leftovermeals.app.favorite.dto;

import lombok.Data;

import java.util.List;
import java.util.Optional;

@Data
public class FavoriteRequestPayload {
    private FavoriteBody favoriteBody;
    private List<Integer> targetRecipeIds;

    public Optional<FavoriteBody> favoriteBody() {
        return Optional.ofNullable(this.favoriteBody);
    }
}
