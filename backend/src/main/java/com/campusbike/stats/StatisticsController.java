package com.campusbike.stats;

import com.campusbike.bike.BikeRepository;
import com.campusbike.bike.BikeStatus;
import com.campusbike.common.api.ApiResponse;
import com.campusbike.maintenance.MaintenanceRepository;
import com.campusbike.maintenance.MaintenanceStatus;
import com.campusbike.order.OrderRepository;
import com.campusbike.order.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@RestController
@RequestMapping("/api/public/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    private final BikeRepository bikeRepository;
    private final OrderRepository orderRepository;
    private final MaintenanceRepository maintenanceRepository;

    @GetMapping
    public ApiResponse<StatisticsDto> get() {
        StatisticsDto dto = new StatisticsDto();

        long totalBikes = bikeRepository.count();
        long availableBikes = bikeRepository.findAll().stream().filter(b -> b.getStatus() == BikeStatus.AVAILABLE).count();
        long rentedBikes = bikeRepository.findAll().stream().filter(b -> b.getStatus() == BikeStatus.RENTED).count();
        long maintenanceBikes = bikeRepository.findAll().stream().filter(b -> b.getStatus() == BikeStatus.MAINTENANCE || b.getStatus() == BikeStatus.BROKEN).count();

        var orders = orderRepository.findAll();
        long totalOrders = orders.size();
        long activeOrders = orders.stream().filter(o -> o.getStatus() == OrderStatus.ACTIVE).count();
        long completedOrders = orders.stream().filter(o -> o.getStatus() == OrderStatus.COMPLETED).count();

        var maints = maintenanceRepository.findAll();
        long pendingMaintenances = maints.stream().filter(m -> m.getStatus() == MaintenanceStatus.PENDING).count();

        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);

        BigDecimal revenueToday = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED && o.getEndTime() != null && o.getEndTime().isAfter(todayStart))
                .map(o -> o.getCost() == null ? BigDecimal.ZERO : o.getCost())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal revenueThisWeek = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED && o.getEndTime() != null && o.getEndTime().isAfter(weekAgo))
                .map(o -> o.getCost() == null ? BigDecimal.ZERO : o.getCost())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal revenueTotal = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED && o.getCost() != null)
                .map(o -> o.getCost())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        dto.setTotalBikes(totalBikes);
        dto.setAvailableBikes(availableBikes);
        dto.setRentedBikes(rentedBikes);
        dto.setMaintenanceBikes(maintenanceBikes);
        dto.setTotalOrders(totalOrders);
        dto.setActiveOrders(activeOrders);
        dto.setCompletedOrders(completedOrders);
        dto.setPendingMaintenances(pendingMaintenances);
        dto.setRevenueToday(revenueToday);
        dto.setRevenueThisWeek(revenueThisWeek);
        dto.setRevenueTotal(revenueTotal);

        return ApiResponse.ok(dto);
    }
}
