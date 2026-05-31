package com.campusbike.bike;

import com.campusbike.common.api.ApiResponse;
import com.campusbike.common.auth.AuthGuards;
import com.campusbike.common.exception.ApiException;
import com.campusbike.order.Order;
import com.campusbike.order.OrderRepository;
import com.campusbike.order.OrderStatus;
import com.campusbike.user.User;
import com.campusbike.user.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bikes")
@RequiredArgsConstructor
public class BikeController {
    private final BikeRepository bikeRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @GetMapping
    public ApiResponse<List<BikeDto>> list() {
        List<BikeDto> data = bikeRepository.findAll().stream().map(BikeDto::from).collect(Collectors.toList());
        return ApiResponse.ok(data);
    }

    /**
     * 管理员查看所有单车使用情况：未使用/使用中/维修中，并且当使用中时能看到是哪个用户在使用哪辆车。
     */
    @GetMapping("/usage")
    public ApiResponse<List<BikeUsageDto>> usage() {
        AuthGuards.requireAdmin();

        List<Bike> bikes = bikeRepository.findAll();
        List<Order> activeOrders = orderRepository.findByStatusOrderByStartTimeDesc(OrderStatus.ACTIVE);

        Map<Long, Order> activeOrderByBikeId = activeOrders.stream()
                .collect(Collectors.toMap(Order::getBikeId, Function.identity(), (a, b) -> a));

        var userIds = activeOrders.stream().map(Order::getUserId).distinct().collect(Collectors.toList());
        Map<Long, User> userById = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        List<BikeUsageDto> data = bikes.stream().map(b -> {
            BikeUsageDto dto = new BikeUsageDto();
            dto.setBike(BikeDto.from(b));
            Order active = activeOrderByBikeId.get(b.getId());
            if (active != null) {
                dto.setActiveOrderId(active.getId());
                dto.setActiveUserId(active.getUserId());
                User u = userById.get(active.getUserId());
                if (u != null) {
                    dto.setActiveUsername(u.getUsername());
                    dto.setActiveUserName(u.getName());
                }
            }
            return dto;
        }).collect(Collectors.toList());

        return ApiResponse.ok(data);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<BikeDto> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest req) {
        AuthGuards.requireAdmin();
        Bike bike = bikeRepository.findById(id).orElseThrow(() -> new ApiException("单车不存在"));
        bike.setStatus(req.getStatus());
        bikeRepository.save(bike);
        return ApiResponse.ok(BikeDto.from(bike));
    }

    @Data
    public static class UpdateStatusRequest {
        @NotNull
        private BikeStatus status;
    }
}
