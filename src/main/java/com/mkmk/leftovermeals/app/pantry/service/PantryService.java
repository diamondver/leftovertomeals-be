package com.mkmk.leftovermeals.app.pantry.service;

import com.mkmk.leftovermeals.app.pantry.PantryItem;
import com.mkmk.leftovermeals.app.pantry.PantryItemRepository;
import com.mkmk.leftovermeals.app.pantry.dto.PantryRequestPayload;
import com.mkmk.leftovermeals.core.service.BaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequestScope
public class PantryService extends BaseService<PantryRequestPayload> {

    @Autowired
    private PantryItemRepository pantryItemRepository;

    public List<PantryItem> getPantryItems(Integer userId) {
        return pantryItemRepository.findByUserId(userId);
    }

    public PantryItem addPantryItem() {
        PantryItem item = this.request().getPantryItem();
        if (item == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pantry item body is required");
        }
        item.setUserId(this.request().getUserId());
        return pantryItemRepository.save(item);
    }

    public PantryItem updatePantryItem() {
        Integer id = this.request().getId();
        PantryItem requestItem = this.request().getPantryItem();

        if (requestItem == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pantry item body is required");
        }

        requestItem.setId(id);
        requestItem.setUserId(this.request().getUserId());
        return pantryItemRepository.save(requestItem);
    }

    public void deletePantryItem() {
        Integer id = this.request().getId();
        pantryItemRepository.deleteById(id);
    }
}
