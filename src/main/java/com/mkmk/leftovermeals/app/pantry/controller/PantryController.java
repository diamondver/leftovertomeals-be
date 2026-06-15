package com.mkmk.leftovermeals.app.pantry.controller;

import com.mkmk.leftovermeals.app.pantry.PantryItem;
import com.mkmk.leftovermeals.app.pantry.dto.PantryRequestPayload;
import com.mkmk.leftovermeals.app.pantry.service.PantryService;
import com.mkmk.leftovermeals.core.controller.ActionMessage;
import com.mkmk.leftovermeals.core.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users/{userId}/pantry")
public class PantryController extends BaseController {

    @Autowired
    private PantryService pantryService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getPantry(@PathVariable Integer userId) {
        return this.data(pantryService.getPantryItems(userId)).sendResponse();
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addPantryItem(
            @PathVariable Integer userId,
            @RequestBody PantryItem item) {
        PantryRequestPayload payload = new PantryRequestPayload();
        payload.setUserId(userId);
        payload.setPantryItem(item);
        this.pantryService.request(payload);
        return this.data(this.pantryService.addPantryItem())
                .setAction(ActionMessage.CREATED)
                .sendResponse();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePantryItem(
            @PathVariable Integer userId,
            @PathVariable Integer id,
            @RequestBody PantryItem item) {
        PantryRequestPayload payload = new PantryRequestPayload();
        payload.setUserId(userId);
        payload.setId(id);
        payload.setPantryItem(item);
        this.pantryService.request(payload);
        return this.data(this.pantryService.updatePantryItem()).sendResponse();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePantryItem(
            @PathVariable Integer userId,
            @PathVariable Integer id) {
        PantryRequestPayload payload = new PantryRequestPayload();
        payload.setUserId(userId);
        payload.setId(id);
        this.pantryService.request(payload);
        this.pantryService.deletePantryItem();
        return this.data(null)
                .setAction(ActionMessage.DELETED)
                .sendResponse();
    }
}
