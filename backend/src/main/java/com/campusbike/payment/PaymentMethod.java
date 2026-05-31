package com.campusbike.payment;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentMethod {
    WALLET,
    ALIPAY,
    WECHAT,
    CREDITCARD

    ;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static PaymentMethod fromJson(String value) {
        if (value == null) return null;
        return PaymentMethod.valueOf(value.trim().toUpperCase());
    }
}
