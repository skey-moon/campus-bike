DELETE FROM `auth_token`;
DELETE FROM `payment`;
DELETE FROM `maintenance`;
DELETE FROM `orders`;
DELETE FROM `bike`;
DELETE FROM `user`;

INSERT INTO `user` (`id`, `username`, `password`, `role`, `name`, `student_id`, `phone`, `avatar`) VALUES
  (1, 'admin', 'admin123', 'ADMIN', 'Admin', NULL, '13800138000', NULL),
  (2, 'user1', 'user123', 'USER', 'Zhang San', '2024001', '13800138001', NULL),
  (3, 'user2', 'user123', 'USER', 'Li Si', '2024002', '13800138002', NULL);

INSERT INTO `bike` (`id`, `bike_code`, `status`, `latitude`, `longitude`, `battery_level`, `last_maintenance_date`, `model`) VALUES
  (1,  'B001', 'AVAILABLE',    39.9042, 116.4074, 86, '2026-01-20', 'Model-A'),
  (2,  'B002', 'AVAILABLE',    39.9050, 116.4080, 72, '2026-01-15', 'Model-B'),
  (3,  'B003', 'RENTED',       39.9030, 116.4065, 90, '2026-01-05', 'Model-C'),
  (4,  'B004', 'MAINTENANCE',  39.9048, 116.4092, 55, '2026-01-28', 'Model-A'),
  (5,  'B005', 'AVAILABLE',    39.9062, 116.4102, 65, '2026-01-10', 'Model-B'),
  (6,  'B006', 'AVAILABLE',    39.9070, 116.4110, 78, '2026-01-12', 'Model-C'),
  (7,  'B007', 'AVAILABLE',    39.9025, 116.4058, 88, '2026-01-18', 'Model-A'),
  (8,  'B008', 'AVAILABLE',    39.9018, 116.4049, 80, '2026-01-08', 'Model-B'),
  (9,  'B009', 'AVAILABLE',    39.9080, 116.4120, 69, '2026-01-22', 'Model-C'),
  (10, 'B010', 'AVAILABLE',    39.9090, 116.4130, 92, '2026-01-25', 'Model-A'),
  (11, 'B011', 'AVAILABLE',    39.9036, 116.4089, 61, '2026-01-13', 'Model-B'),
  (12, 'B012', 'AVAILABLE',    39.9057, 116.4069, 74, '2026-01-17', 'Model-C'),
  (13, 'B013', 'AVAILABLE',    39.9069, 116.4087, 83, '2026-01-21', 'Model-A'),
  (14, 'B014', 'AVAILABLE',    39.9029, 116.4098, 58, '2026-01-24', 'Model-B'),
  (15, 'B015', 'AVAILABLE',    39.9078, 116.4079, 79, '2026-01-26', 'Model-C');

INSERT INTO `orders` (`id`, `user_id`, `bike_id`, `start_time`, `end_time`, `duration`, `cost`, `status`, `start_lat`, `start_lng`, `end_lat`, `end_lng`, `payment_status`) VALUES
  (1, 2, 3, DATE_SUB(NOW(), INTERVAL 20 MINUTE), NULL, NULL, NULL, 'ACTIVE', 39.9042, 116.4074, NULL, NULL, 'PENDING'),
  (2, 2, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 40 MINUTE, 40, 2.00, 'COMPLETED', 39.9052, 116.4084, 39.9060, 116.4090, 'PAID'),
  (3, 3, 5, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 20 MINUTE, 20, 1.00, 'COMPLETED', 39.9032, 116.4064, 39.9039, 116.4070, 'PAID');

INSERT INTO `maintenance` (`id`, `user_id`, `bike_id`, `description`, `status`, `created_at`, `updated_at`, `handler_id`, `remarks`) VALUES
  (1, 3, 4, 'Chain is loose', 'PENDING', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 1, 'Pending');

INSERT INTO `payment` (`id`, `order_id`, `user_id`, `amount`, `payment_method`, `status`, `transaction_id`, `created_at`) VALUES
  (1, 2, 2, 2.00, 'WECHAT', 'SUCCESS', 'WX123456789', DATE_SUB(NOW(), INTERVAL 2 DAY));
