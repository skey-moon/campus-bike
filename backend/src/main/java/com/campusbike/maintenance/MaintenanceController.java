package com.campusbike.maintenance;

import com.campusbike.common.api.ApiResponse;
import com.campusbike.common.auth.AuthContext;
import com.campusbike.common.auth.AuthGuards;
import com.campusbike.user.User;
import com.campusbike.user.UserRole;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/maintenances")
@RequiredArgsConstructor
public class MaintenanceController {
    private final MaintenanceRepository maintenanceRepository;
    private final MaintenanceService maintenanceService;

    @GetMapping
    public ApiResponse<List<MaintenanceDto>> list(@RequestParam(required = false) Long userId) {
        User current = AuthGuards.requireUser();
        List<Maintenance> data;
        if (current.getRole() == UserRole.ADMIN) {
            data = (userId != null) ? maintenanceRepository.findByUserIdOrderByCreatedAtDesc(userId) : maintenanceRepository.findAll();
        } else {
            data = maintenanceRepository.findByUserIdOrderByCreatedAtDesc(current.getId());
        }
        return ApiResponse.ok(data.stream().map(MaintenanceDto::from).collect(Collectors.toList()));
    }

    @PostMapping
    public ApiResponse<MaintenanceDto> create(@Valid @RequestBody CreateMaintenanceRequest req) {
        User current = AuthGuards.requireUser();
        Maintenance m = maintenanceService.create(current.getId(), req.getBikeId(), req.getDescription());
        return ApiResponse.ok(MaintenanceDto.from(m));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<MaintenanceDto> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest req) {
        AuthGuards.requireAdmin();
        User admin = AuthContext.get();
        Maintenance m = maintenanceService.updateStatus(id, req.getStatus(), admin != null ? admin.getId() : null, req.getRemarks());
        return ApiResponse.ok(MaintenanceDto.from(m));
    }

    @Data
    public static class CreateMaintenanceRequest {
        @NotNull
        private Long bikeId;
        @NotBlank
        private String description;
    }

    @Data
    public static class UpdateStatusRequest {
        @NotNull
        private MaintenanceStatus status;
        private String remarks;
    }
}
