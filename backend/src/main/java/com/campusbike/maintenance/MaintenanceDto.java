package com.campusbike.maintenance;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MaintenanceDto {
    private Long id;
    private Long userId;
    private Long bikeId;
    private String description;
    private MaintenanceStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long handlerId;
    private String remarks;

    public static MaintenanceDto from(Maintenance m) {
        MaintenanceDto dto = new MaintenanceDto();
        dto.setId(m.getId());
        dto.setUserId(m.getUserId());
        dto.setBikeId(m.getBikeId());
        dto.setDescription(m.getDescription());
        dto.setStatus(m.getStatus());
        dto.setCreatedAt(m.getCreatedAt());
        dto.setUpdatedAt(m.getUpdatedAt());
        dto.setHandlerId(m.getHandlerId());
        dto.setRemarks(m.getRemarks());
        return dto;
    }
}
