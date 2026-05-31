package com.campusbike.bike;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum BikeStatus {
    AVAILABLE,
    RENTED,
    MAINTENANCE,
    BROKEN

    ;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static BikeStatus fromJson(String value) {
        if (value == null) return null;
        return BikeStatus.valueOf(value.trim().toUpperCase());
    }
}
