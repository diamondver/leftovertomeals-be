package com.mkmk.leftovermeals.app.pantry.dto;

import com.mkmk.leftovermeals.app.pantry.PantryItem;
import lombok.Data;

@Data
public class PantryRequestPayload {
    private Integer userId;
    private Integer id;
    private PantryItem pantryItem;
}
