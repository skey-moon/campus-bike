package com.campusbike.order;

import com.campusbike.bike.Bike;
import com.campusbike.bike.BikeRepository;
import com.campusbike.common.api.ApiResponse;
import com.campusbike.common.auth.AuthContext;
import com.campusbike.common.auth.AuthGuards;
import com.campusbike.common.exception.ApiException;
import com.campusbike.payment.PaymentRepository;
import com.campusbike.user.User;
import com.campusbike.user.UserRole;
import com.campusbike.user.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final UserRepository userRepository;
    private final BikeRepository bikeRepository;
    private final PaymentRepository paymentRepository;

    @GetMapping
    public ApiResponse<List<OrderDto>> list(@RequestParam(required = false) Long userId) {
        User current = AuthGuards.requireUser();
        List<Order> orders;
        if (current.getRole() == UserRole.ADMIN) {
            orders = (userId != null) ? orderRepository.findByUserIdOrderByStartTimeDesc(userId) : orderRepository.findAll();
        } else {
            orders = orderRepository.findByUserIdOrderByStartTimeDesc(current.getId());
        }

        var userIds = orders.stream().map(Order::getUserId).distinct().collect(Collectors.toList());
        var bikeIds = orders.stream().map(Order::getBikeId).distinct().collect(Collectors.toList());

        Map<Long, User> userById = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        Map<Long, Bike> bikeById = bikeRepository.findAllById(bikeIds).stream()
                .collect(Collectors.toMap(Bike::getId, Function.identity()));

        List<OrderDto> data = orders.stream().map(o -> {
            OrderDto dto = OrderDto.from(o);
            User u = userById.get(o.getUserId());
            if (u != null) {
                dto.setUsername(u.getUsername());
                dto.setUserName(u.getName());
            }
            Bike b = bikeById.get(o.getBikeId());
            if (b != null) {
                dto.setBikeCode(b.getBikeCode());
                dto.setBikeModel(b.getModel());
            }
            return dto;
        }).collect(Collectors.toList());

        return ApiResponse.ok(data);
    }

    @GetMapping("/active")
    public ApiResponse<OrderDto> active(@RequestParam(required = false) Long userId) {
        User current = AuthGuards.requireUser();
        Long targetUserId = current.getRole() == UserRole.ADMIN && userId != null ? userId : current.getId();
        Order active = orderRepository.findFirstByUserIdAndStatus(targetUserId, OrderStatus.ACTIVE).orElse(null);
        return ApiResponse.ok(enrich(OrderDto.from(active)));
    }

    @PostMapping
    public ApiResponse<OrderDto> create(@Valid @RequestBody CreateOrderRequest req) {
        User current = AuthContext.get();
        if (current == null) throw new ApiException("未登录");
        LocalDateTime startTime = parseStartTime(req.getStartTime());
        Order order = orderService.create(current.getId(), req.getBikeId(), req.getStartLocation().getLatitude(), req.getStartLocation().getLongitude(), startTime);
        return ApiResponse.ok(enrich(OrderDto.from(order)));
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<OrderDto> complete(@PathVariable Long id, @Valid @RequestBody CompleteOrderRequest req) {
        User current = AuthGuards.requireUser();
        Order target = orderRepository.findById(id).orElseThrow(() -> new ApiException("订单不存在"));
        if (current.getRole() != UserRole.ADMIN && !target.getUserId().equals(current.getId())) {
            throw new ApiException("无权限结束该订单");
        }
        Order order = orderService.complete(id, req.getEndLocation().getLatitude(), req.getEndLocation().getLongitude());
        return ApiResponse.ok(enrich(OrderDto.from(order)));
    }

    /**
     * 管理员强制结束进行中的订单并完成还车。
     */
    @PostMapping("/{id}/admin-complete")
    public ApiResponse<OrderDto> adminComplete(@PathVariable Long id, @Valid @RequestBody CompleteOrderRequest req) {
        AuthGuards.requireAdmin();
        Order order = orderService.complete(id, req.getEndLocation().getLatitude(), req.getEndLocation().getLongitude());
        return ApiResponse.ok(enrich(OrderDto.from(order)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        User current = AuthGuards.requireUser();
        Order target = orderRepository.findById(id).orElseThrow(() -> new ApiException("订单不存在"));

        if (current.getRole() != UserRole.ADMIN && !target.getUserId().equals(current.getId())) {
            throw new ApiException("无权限删除该订单");
        }
        if (target.getStatus() == OrderStatus.ACTIVE) {
            throw new ApiException("进行中的订单无法删除");
        }

        paymentRepository.findByOrderId(id).forEach(paymentRepository::delete);
        orderRepository.delete(target);
        return ApiResponse.ok(null);
    }

    @Data
    public static class CreateOrderRequest {
        @NotNull
        private Long bikeId;
        @NotNull
        private Location startLocation;
        /**
         * 允许前端传入租车开始时间（例如来自 datetime-local：yyyy-MM-dd'T'HH:mm）。
         * 不传则使用服务端当前时间。
         */
        private String startTime;
    }

    @Data
    public static class CompleteOrderRequest {
        @NotNull
        private Location endLocation;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Location {
        private double latitude;
        private double longitude;
        
        public Location() {}
        
        public Location(double latitude, double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    private OrderDto enrich(OrderDto dto) {
        if (dto == null) return null;
        User u = userRepository.findById(dto.getUserId()).orElse(null);
        if (u != null) {
            dto.setUsername(u.getUsername());
            dto.setUserName(u.getName());
        }
        Bike b = bikeRepository.findById(dto.getBikeId()).orElse(null);
        if (b != null) {
            dto.setBikeCode(b.getBikeCode());
            dto.setBikeModel(b.getModel());
        }
        return dto;
    }

    private LocalDateTime parseStartTime(String value) {
        if (value == null || value.isBlank()) return null;
        String v = value.trim();

        // Common from <input type="datetime-local">: 2026-02-09T22:30
        try {
            return LocalDateTime.parse(v, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        } catch (DateTimeParseException ignored) {
        }

        try {
            return LocalDateTime.parse(v, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        } catch (DateTimeParseException ignored) {
        }

        // Fallback to ISO_LOCAL_DATE_TIME
        try {
            return LocalDateTime.parse(v);
        } catch (DateTimeParseException e) {
            throw new ApiException("startTime 格式不正确");
        }
    }
}
