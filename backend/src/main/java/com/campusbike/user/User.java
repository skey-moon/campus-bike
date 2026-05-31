package com.campusbike.user;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(nullable = false, length = 128)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserRole role;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(name = "student_id", length = 32)
    private String studentId;

    @Column(length = 32)
    private String phone;

    @Column(length = 255)
    private String avatar;

    @Column(length = 500)
    private String bio;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balance;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
}
