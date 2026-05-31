package com.campusbike.auth;

import com.campusbike.common.api.ApiResponse;
import com.campusbike.token.TokenService;
import com.campusbike.user.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final TokenService tokenService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        User user = userRepository.findByUsername(req.getUsername()).orElse(null);
        if (user == null || !user.getPassword().equals(req.getPassword())) {
            return ApiResponse.error("用户名或密码错误");
        }
        String token = tokenService.issue(user);
        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUser(UserDto.from(user));
        return ApiResponse.ok(resp);
    }

    @PostMapping("/register")
    public ApiResponse<UserDto> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            return ApiResponse.error("用户名已存在");
        }
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(req.getPassword());
        user.setRole(UserRole.USER);
        user.setName(req.getName());
        user.setStudentId(req.getStudentId());
        user.setPhone(req.getPhone());
        user.setAvatar(req.getAvatar());
        user.setBalance(BigDecimal.ZERO);
        user.setCreatedAt(LocalDateTime.now());
        try {
            User saved = userRepository.save(user);
            return ApiResponse.ok(UserDto.from(saved));
        } catch (Exception e) {
            // Log and return friendly message
            System.err.println("[AuthController] 注册失败: " + e.getMessage());
            e.printStackTrace();
            return ApiResponse.error("注册失败: " + (e.getMessage() != null ? e.getMessage() : "服务器错误"));
        }
    }

    @Data
    public static class LoginRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
    }

    @Data
    public static class RegisterRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
        @NotBlank
        private String name;
        private String studentId;
        private String phone;
        private String avatar;
    }

    @Data
    public static class LoginResponse {
        private String token;
        private UserDto user;
    }
}
