package com.campusbike.order;

import com.campusbike.bike.Bike;
import com.campusbike.bike.BikeRepository;
import com.campusbike.bike.BikeStatus;
import com.campusbike.common.exception.ApiException;
import com.campusbike.geofence.GeofenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final BikeRepository bikeRepository;
    private final GeofenceService geofenceService;

    @Transactional
    public Order create(Long userId, Long bikeId, double startLat, double startLng, LocalDateTime startTime) {
        orderRepository.findFirstByUserIdAndStatus(userId, OrderStatus.ACTIVE)
                .ifPresent(o -> {
                    throw new ApiException("存在进行中的订单，无法再次开锁");
                });
        orderRepository.findFirstByUserIdAndStatusAndPaymentStatus(userId, OrderStatus.COMPLETED, PaymentStatus.PENDING)
                .ifPresent(o -> {
                    throw new ApiException("存在未支付订单，完成支付后才能开锁");
                });

        geofenceService.ensureAllowedToRide(startLat, startLng);

        Bike bike = bikeRepository.findById(bikeId).orElseThrow(() -> new ApiException("单车不存在"));
        if (bike.getStatus() != BikeStatus.AVAILABLE) {
            throw new ApiException("单车不可用");
        }

        bike.setStatus(BikeStatus.RENTED);
        bikeRepository.save(bike);

        Order order = new Order();
        order.setUserId(userId);
        order.setBikeId(bikeId);
        order.setStartTime(startTime != null ? startTime : LocalDateTime.now());
        order.setStatus(OrderStatus.ACTIVE);
        order.setStartLat(startLat);
        order.setStartLng(startLng);
        order.setPaymentStatus(PaymentStatus.PENDING);
        return orderRepository.save(order);
    }

    @Transactional
    public Order complete(Long orderId, double endLat, double endLng) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ApiException("订单不存在"));
        if (order.getStatus() != OrderStatus.ACTIVE) {
            throw new ApiException("订单不可结束");
        }

        geofenceService.ensureAllowedToPark(endLat, endLng);

        LocalDateTime end = LocalDateTime.now();
        long minutes = Math.max(1, Duration.between(order.getStartTime(), end).toMinutes());
        int hours = (int) Math.max(1, Math.ceil(minutes / 60.0));
        BigDecimal cost = BigDecimal.valueOf(hours).multiply(BigDecimal.valueOf(2));

        order.setEndTime(end);
        order.setDuration((int) minutes);
        order.setCost(cost);
        order.setStatus(OrderStatus.COMPLETED);
        order.setEndLat(endLat);
        order.setEndLng(endLng);

        Bike bike = bikeRepository.findById(order.getBikeId()).orElse(null);
        if (bike != null) {
            bike.setStatus(BikeStatus.AVAILABLE);
            bikeRepository.save(bike);
        }

        return orderRepository.save(order);
    }
}
