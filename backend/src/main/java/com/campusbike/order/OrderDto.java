package com.campusbike.order;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDto {
    private Long id;
    private Long userId;
    private String username;
    private String userName;
    private Long bikeId;
    private String bikeCode;
    private String bikeModel;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;
    private BigDecimal cost;
    private OrderStatus status;
    private LocationDto startLocation;
    private LocationDto endLocation;
    private PaymentStatus paymentStatus;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getBikeCode() {
        return bikeCode;
    }

    public void setBikeCode(String bikeCode) {
        this.bikeCode = bikeCode;
    }

    public String getBikeModel() {
        return bikeModel;
    }

    public void setBikeModel(String bikeModel) {
        this.bikeModel = bikeModel;
    }

    public static OrderDto from(Order order) {
        if (order == null) return null;
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setUserId(order.getUserId());
        dto.setBikeId(order.getBikeId());
        dto.setStartTime(order.getStartTime());
        dto.setEndTime(order.getEndTime());
        dto.setDuration(order.getDuration());
        dto.setCost(order.getCost());
        dto.setStatus(order.getStatus());
        dto.setStartLocation(new LocationDto(order.getStartLat(), order.getStartLng()));
        if (order.getEndLat() != null && order.getEndLng() != null) {
            dto.setEndLocation(new LocationDto(order.getEndLat(), order.getEndLng()));
        }
        dto.setPaymentStatus(order.getPaymentStatus());
        return dto;
    }

    @Data
    public static class LocationDto {
        private final double latitude;
        private final double longitude;
    }
}
