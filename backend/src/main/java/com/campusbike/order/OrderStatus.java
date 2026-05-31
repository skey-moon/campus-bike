package com.campusbike.order;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum OrderStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED

    ;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static OrderStatus fromJson(String value) {
        if (value == null) return null;
        return OrderStatus.valueOf(value.trim().toUpperCase());
    }
}
