package com.campusbike.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByStartTimeDesc(Long userId);

    List<Order> findByStatusOrderByStartTimeDesc(OrderStatus status);

    Optional<Order> findFirstByBikeIdAndStatus(Long bikeId, OrderStatus status);

    Optional<Order> findFirstByUserIdAndStatus(Long userId, OrderStatus status);

    Optional<Order> findFirstByUserIdAndStatusAndPaymentStatus(Long userId, OrderStatus status, PaymentStatus paymentStatus);

    List<Order> findByUserIdAndStartTimeBetween(Long userId, LocalDateTime start, LocalDateTime end);
}
