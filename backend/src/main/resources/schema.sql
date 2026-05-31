SET NAMES utf8mb4;

DROP TABLE IF EXISTS `payment`;
DROP TABLE IF EXISTS `maintenance`;
DROP TABLE IF EXISTS `orders`;
DROP TABLE IF EXISTS `geofence`;
DROP TABLE IF EXISTS `bike`;
DROP TABLE IF EXISTS `auth_token`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(64) NOT NULL UNIQUE,
  `password` VARCHAR(128) NOT NULL,
  `role` VARCHAR(16) NOT NULL,
  `name` VARCHAR(64) NOT NULL,
  `student_id` VARCHAR(32) NULL,
  `phone` VARCHAR(32) NULL,
  `avatar` TEXT NULL,
  `bio` VARCHAR(500) NULL,
  `balance` DECIMAL(12,2) NOT NULL DEFAULT 0,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `auth_token` (
  `token` VARCHAR(64) PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `created_at` DATETIME NOT NULL,
  `expire_at` DATETIME NOT NULL,
  INDEX (`user_id`)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `bike` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `bike_code` VARCHAR(32) NOT NULL UNIQUE,
  `status` VARCHAR(16) NOT NULL,
  `latitude` DOUBLE NOT NULL,
  `longitude` DOUBLE NOT NULL,
  `battery_level` INT NULL,
  `last_maintenance_date` DATE NULL,
  `model` VARCHAR(64) NULL
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `geofence` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(64) NOT NULL,
  `type` VARCHAR(16) NOT NULL,
  `points` TEXT NOT NULL,
  `enabled` TINYINT(1) NOT NULL DEFAULT 1,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `orders` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `bike_id` BIGINT NOT NULL,
  `start_time` DATETIME NOT NULL,
  `end_time` DATETIME NULL,
  `duration` INT NULL,
  `cost` DECIMAL(10,2) NULL,
  `status` VARCHAR(16) NOT NULL,
  `start_lat` DOUBLE NOT NULL,
  `start_lng` DOUBLE NOT NULL,
  `end_lat` DOUBLE NULL,
  `end_lng` DOUBLE NULL,
  `payment_status` VARCHAR(16) NOT NULL,
  INDEX (`user_id`),
  INDEX (`bike_id`)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `maintenance` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `bike_id` BIGINT NOT NULL,
  `description` VARCHAR(500) NOT NULL,
  `status` VARCHAR(16) NOT NULL,
  `created_at` DATETIME NOT NULL,
  `updated_at` DATETIME NULL,
  `handler_id` BIGINT NULL,
  `remarks` VARCHAR(500) NULL,
  INDEX (`user_id`),
  INDEX (`bike_id`)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `payment` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `payment_method` VARCHAR(16) NOT NULL,
  `status` VARCHAR(16) NOT NULL,
  `transaction_id` VARCHAR(64) NULL,
  `created_at` DATETIME NOT NULL,
  INDEX (`order_id`),
  INDEX (`user_id`)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
