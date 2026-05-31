package com.campusbike.bike;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BikeDto {
    private Long id;
    private String bikeCode;
    private BikeStatus status;
    private LocationDto location;
    private Integer batteryLevel;
    private LocalDate lastMaintenanceDate;
    private String model;

    public static BikeDto from(Bike bike) {
        BikeDto dto = new BikeDto();
        dto.setId(bike.getId());
        dto.setBikeCode(bike.getBikeCode());
        dto.setStatus(bike.getStatus());
        dto.setLocation(new LocationDto(bike.getLatitude(), bike.getLongitude(), null, null));
        dto.setBatteryLevel(bike.getBatteryLevel());
        dto.setLastMaintenanceDate(bike.getLastMaintenanceDate());
        dto.setModel(bike.getModel());
        return dto;
    }

    @Data
    public static class LocationDto {
        private final double latitude;
        private final double longitude;
        private final String name;
        private final String address;
    }
}
