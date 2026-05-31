package com.campusbike.order;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentStatus {
    PENDING,
    PAID,
    FAILED

    ;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static PaymentStatus fromJson(String value) {
        if (value == null) return null;
        return PaymentStatus.valueOf(value.trim().toUpperCase());
    }
}
