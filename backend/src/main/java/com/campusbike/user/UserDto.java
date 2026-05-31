package com.campusbike.user;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserDto {
    private Long id;
    private String username;
    private UserRole role;
    private String name;
    private String studentId;
    private String phone;
    private String avatar;
    private String bio;
    private BigDecimal balance;
    private LocalDateTime createdAt;

    public static UserDto from(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setName(user.getName());
        dto.setStudentId(user.getStudentId());
        dto.setPhone(user.getPhone());
        dto.setAvatar(user.getAvatar());
        dto.setBio(user.getBio());
        dto.setBalance(user.getBalance());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}
