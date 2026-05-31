package com.campusbike.maintenance;

import com.campusbike.bike.Bike;
import com.campusbike.bike.BikeRepository;
import com.campusbike.bike.BikeStatus;
import com.campusbike.common.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MaintenanceService {
    private final MaintenanceRepository maintenanceRepository;
    private final BikeRepository bikeRepository;

    @Transactional
    public Maintenance create(Long userId, Long bikeId, String description) {
        Bike bike = bikeRepository.findById(bikeId).orElseThrow(() -> new ApiException("单车不存在"));
        bike.setStatus(BikeStatus.MAINTENANCE);
        bikeRepository.save(bike);

        Maintenance m = new Maintenance();
        m.setUserId(userId);
        m.setBikeId(bikeId);
        m.setDescription(description);
        m.setStatus(MaintenanceStatus.PENDING);
        m.setCreatedAt(LocalDateTime.now());
        return maintenanceRepository.save(m);
    }

    @Transactional
    public Maintenance updateStatus(Long id, MaintenanceStatus status, Long handlerId, String remarks) {
        Maintenance m = maintenanceRepository.findById(id).orElseThrow(() -> new ApiException("报修记录不存在"));
        m.setStatus(status);
        m.setUpdatedAt(LocalDateTime.now());
        if (handlerId != null) m.setHandlerId(handlerId);
        if (remarks != null) m.setRemarks(remarks);
        maintenanceRepository.save(m);

        if (status == MaintenanceStatus.COMPLETED) {
            Bike bike = bikeRepository.findById(m.getBikeId()).orElse(null);
            if (bike != null) {
                bike.setStatus(BikeStatus.AVAILABLE);
                bikeRepository.save(bike);
            }
        }
        return m;
    }
}
