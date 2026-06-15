package com.mkmk.leftovermeals.core.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class Measurement {
    protected Double amount;
    protected String unit;

    @Override
    public String toString() {
        if (amount == null) return unit != null ? unit : "";
        return amount + " " + (unit != null ? unit : "");
    }
}
