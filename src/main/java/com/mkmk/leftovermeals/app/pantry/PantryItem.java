package com.mkmk.leftovermeals.app.pantry;

import com.mkmk.leftovermeals.core.model.Measurement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PantryItem extends Measurement {
    private Integer id;
    private Integer userId;
    private Integer ingredientId;
    private String ingredientName;
    private LocalDate expirationDate;
}
