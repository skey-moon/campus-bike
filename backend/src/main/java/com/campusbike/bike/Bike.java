package com.campusbike.bike;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "bike")
public class Bike {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bike_code", nullable = false, unique = true, length = 32)
    private String bikeCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private BikeStatus status;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "battery_level")
    private Integer batteryLevel;

    @Column(name = "last_maintenance_date")
    private LocalDate lastMaintenanceDate;

    @Column(length = 64)
    private String model;
}
