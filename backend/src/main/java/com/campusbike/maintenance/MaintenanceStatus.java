package com.campusbike.maintenance;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum MaintenanceStatus {
    PENDING,
    PROCESSING,
    COMPLETED

    ;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static MaintenanceStatus fromJson(String value) {
        if (value == null) return null;
        return MaintenanceStatus.valueOf(value.trim().toUpperCase());
    }
}
