package com.campusbike.bike;

import lombok.Data;

@Data
public class BikeUsageDto {
    private BikeDto bike;

    /**
     * 当前占用该车的进行中订单（如果有）。
     */
    private Long activeOrderId;

    /**
     * 当前使用者信息（如果该车在使用中）。
     */
    private Long activeUserId;
    private String activeUsername;
    private String activeUserName;

    public String getActiveUsername() {
        return activeUsername;
    }

    public void setActiveUsername(String activeUsername) {
        this.activeUsername = activeUsername;
    }

    public String getActiveUserName() {
        return activeUserName;
    }

    public void setActiveUserName(String activeUserName) {
        this.activeUserName = activeUserName;
    }
}
