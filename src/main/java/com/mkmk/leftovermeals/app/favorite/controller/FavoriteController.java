package com.mkmk.leftovermeals.app.favorite.controller;

import com.mkmk.leftovermeals.app.favorite.dto.FavoriteBody;
import com.mkmk.leftovermeals.app.favorite.dto.FavoriteRequestPayload;
import com.mkmk.leftovermeals.app.favorite.service.FavoriteService;
import com.mkmk.leftovermeals.core.controller.ActionMessage;
import com.mkmk.leftovermeals.core.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users/{userId}/favorites")
public class FavoriteController extends BaseController {
    @Autowired
    private FavoriteService favoriteService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getFavorites(@PathVariable Integer userId) {
        FavoriteRequestPayload payload = new FavoriteRequestPayload();
        this.favoriteService.request(payload);
        return this.data(favoriteService.getFavorites(userId)).sendResponse();
    }

    @PostMapping("/{recipeId}")
    public ResponseEntity<Map<String, Object>> addFavorite(
            @PathVariable Integer userId,
            @PathVariable Integer recipeId) {
        FavoriteRequestPayload payload = new FavoriteRequestPayload();
        FavoriteBody body = new FavoriteBody();
        body.setUserId(userId);
        body.setRecipeId(recipeId);
        payload.setFavoriteBody(body);
        this.favoriteService.request(payload);
        return this.data(this.favoriteService.addFavorite())
                .setAction(ActionMessage.CREATED)
                .sendResponse();
    }

    @DeleteMapping("/{recipeId}")
    public ResponseEntity<Map<String, Object>> removeFavorite(
            @PathVariable Integer userId,
            @PathVariable Integer recipeId) {
        FavoriteRequestPayload payload = new FavoriteRequestPayload();
        FavoriteBody body = new FavoriteBody();
        body.setUserId(userId);
        body.setRecipeId(recipeId);
        payload.setFavoriteBody(body);
        this.favoriteService.request(payload);
        this.favoriteService.removeFavorite();
        return this.data(null)
                .setAction(ActionMessage.DELETED)
                .sendResponse();
    }
}
