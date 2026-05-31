package com.campusbike.user;

import com.campusbike.common.api.ApiResponse;
import com.campusbike.common.auth.AuthGuards;
import com.campusbike.common.exception.ApiException;
import com.campusbike.order.OrderRepository;
import com.campusbike.order.OrderStatus;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Objects;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @GetMapping
    public ApiResponse<?> getAll() {
        User current = AuthGuards.requireUser();
        if (current.getRole() != UserRole.ADMIN) {
            throw new ApiException("无权限");
        }
        
        var users = userRepository.findAll();
        var dtos = users.stream().map(UserDto::from).collect(java.util.stream.Collectors.toList());
        return ApiResponse.ok(dtos);
    }

    @GetMapping("/{id}")
    public ApiResponse<UserDto> getUser(@PathVariable Long id) {
        User current = AuthGuards.requireUser();
        if (current.getRole() != UserRole.ADMIN) {
            throw new ApiException("无权限");
        }
        User user = userRepository.findById(id).orElseThrow(() -> new ApiException("用户不存在"));
        return ApiResponse.ok(UserDto.from(user));
    }

    @PatchMapping("/{id}")
    public ApiResponse<UserDto> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest req) {
        User current = AuthGuards.requireUser();
        if (current.getRole() != UserRole.ADMIN) {
            throw new ApiException("无权限");
        }
        User user = userRepository.findById(id).orElseThrow(() -> new ApiException("用户不存在"));
        
        if (req.getName() != null) user.setName(req.getName());
        if (req.getStudentId() != null) user.setStudentId(req.getStudentId());
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        if (req.getAvatar() != null) user.setAvatar(req.getAvatar());
        if (req.getBio() != null) user.setBio(req.getBio());
        if (req.getRole() != null) user.setRole(req.getRole());
        
        userRepository.save(user);
        return ApiResponse.ok(UserDto.from(user));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteUser(@PathVariable Long id) {
        User current = AuthGuards.requireUser();
        if (current.getRole() != UserRole.ADMIN) {
            throw new ApiException("无权限");
        }
        if (id.equals(current.getId())) {
            throw new ApiException("不能删除自己");
        }
        userRepository.deleteById(id);
        return ApiResponse.ok(null);
    }

    @PatchMapping("/profile")
    public ApiResponse<UserDto> updateProfile(@RequestBody UpdateProfileRequest req) {
        User current = AuthGuards.requireUser();
        User user = userRepository.findById(current.getId()).orElseThrow(() -> new ApiException("用户不存在"));
        
        if (req.getName() != null) user.setName(req.getName());
        if (req.getStudentId() != null) user.setStudentId(req.getStudentId());
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        if (req.getAvatar() != null) user.setAvatar(req.getAvatar());
        if (req.getBio() != null) user.setBio(req.getBio());
        
        userRepository.save(user);
        return ApiResponse.ok(UserDto.from(user));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getUserStats() {
        User current = AuthGuards.requireUser();
        
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = monthStart.plusMonths(1);
        
        var todayOrders = orderRepository.findByUserIdAndStartTimeBetween(current.getId(), todayStart, todayEnd);
        var monthOrders = orderRepository.findByUserIdAndStartTimeBetween(current.getId(), monthStart, monthEnd);
        
        BigDecimal todaySpent = todayOrders.stream()
            .filter(o -> o.getStatus() == OrderStatus.COMPLETED && o.getCost() != null)
            .map(o -> o.getCost())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
            
        BigDecimal monthSpent = monthOrders.stream()
            .filter(o -> o.getStatus() == OrderStatus.COMPLETED && o.getCost() != null)
            .map(o -> o.getCost())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("todaySpent", todaySpent);
        stats.put("todayOrders", todayOrders.size());
        stats.put("monthSpent", monthSpent);
        stats.put("monthOrders", monthOrders.size());
        
        return ApiResponse.ok(stats);
    }

    @GetMapping("/wallet")
    public ApiResponse<Map<String, Object>> getWallet() {
        User current = AuthGuards.requireUser();
        User user = userRepository.findById(current.getId()).orElseThrow(() -> new ApiException("用户不存在"));
        Map<String, Object> data = new HashMap<>();
        data.put("balance", Objects.requireNonNullElse(user.getBalance(), BigDecimal.ZERO));
        return ApiResponse.ok(data);
    }

    @PostMapping("/recharge")
    public ApiResponse<Map<String, Object>> recharge(@RequestBody RechargeRequest req) {
        User current = AuthGuards.requireUser();
        if (req == null || req.getAmount() == null) {
            throw new ApiException("充值金额不能为空");
        }
        if (req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException("充值金额必须大于 0");
        }
        User user = userRepository.findById(current.getId()).orElseThrow(() -> new ApiException("用户不存在"));
        BigDecimal currentBalance = Objects.requireNonNullElse(user.getBalance(), BigDecimal.ZERO);
        user.setBalance(currentBalance.add(req.getAmount()));
        userRepository.save(user);

        Map<String, Object> data = new HashMap<>();
        data.put("balance", user.getBalance());
        return ApiResponse.ok(data);
    }

    @Data
    public static class UpdateProfileRequest {
        private String name;
        private String studentId;
        private String phone;
        private String avatar;
        private String bio;
    }

    @Data
    public static class UpdateUserRequest {
        private String name;
        private String studentId;
        private String phone;
        private String avatar;
        private String bio;
        private UserRole role;
    }

    @Data
    public static class RechargeRequest {
        private BigDecimal amount;
    }
}
