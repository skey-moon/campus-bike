-- 添加种子数据（用于测试）

DELETE FROM `payment`;
DELETE FROM `maintenance`;
DELETE FROM `orders`;
DELETE FROM `bike`;
DELETE FROM `auth_token`;
DELETE FROM `user`;

-- 插入用户数据
INSERT INTO `user` (`id`, `username`, `password`, `role`, `name`, `student_id`, `phone`, `avatar`) VALUES
  (1, 'admin', 'admin123', 'admin', '管理员', NULL, '13800138000', NULL),
  (2, 'user1', 'user123', 'user', '张三', '2024001', '13800138001', NULL),
  (3, 'user2', 'user123', 'user', '李四', '2024002', '13800138002', NULL);

-- 插入单车数据
INSERT INTO `bike` (`id`, `bike_code`, `status`, `latitude`, `longitude`, `battery_level`, `last_maintenance_date`, `model`) VALUES
  (1, 'B001', 'available', 39.9042, 116.4074, 86, '2026-01-20', 'A型单车'),
  (2, 'B002', 'available', 39.9050, 116.4080, 72, '2026-01-15', 'B型单车'),
  (3, 'B003', 'rented',    39.9030, 116.4065, 90, '2026-01-05', 'C型单车'),
  (4, 'B004', 'maintenance',39.9048,116.4092, 55, '2026-01-28', 'A型单车'),
  (5, 'B005', 'available', 39.9062, 116.4102, 65, '2026-01-10', 'B型单车'),
  (6, 'B006', 'available', 39.9070, 116.4110, 78, '2026-01-12', 'C型单车'),
  (7, 'B007', 'available', 39.9025, 116.4058, 88, '2026-01-18', 'A型单车'),
  (8, 'B008', 'available', 39.9018, 116.4049, 80, '2026-01-08', 'B型单车'),
  (9, 'B009', 'available', 39.9080, 116.4120, 69, '2026-01-22', 'C型单车'),
  (10,'B010', 'available', 39.9090, 116.4130, 92, '2026-01-25', 'A型单车');

-- 插入订单数据
INSERT INTO `orders` (`id`, `user_id`, `bike_id`, `start_time`, `end_time`, `duration`, `cost`, `status`, `start_lat`, `start_lng`, `end_lat`, `end_lng`, `payment_status`) VALUES
  (1, 2, 3, DATE_SUB(NOW(), INTERVAL 20 MINUTE), NULL, NULL, NULL, 'active', 39.9042, 116.4074, NULL, NULL, 'pending'),
  (2, 2, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 40 MINUTE, 40, 2.00, 'completed', 39.9052, 116.4084, 39.9060, 116.4090, 'paid'),
  (3, 3, 5, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 20 MINUTE, 20, 1.00, 'completed', 39.9032, 116.4064, 39.9039, 116.4070, 'paid');

-- 插入维护数据
INSERT INTO `maintenance` (`id`, `user_id`, `bike_id`, `description`, `status`, `created_at`, `updated_at`, `handler_id`, `remarks`) VALUES
  (1, 3, 4, '车链条松动', 'processing', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 1, '正在维修中');

-- 插入支付数据
INSERT INTO `payment` (`id`, `order_id`, `user_id`, `amount`, `payment_method`, `status`, `transaction_id`, `created_at`) VALUES
  (1, 2, 2, 2.00, 'wechat', 'success', 'WX123456789', DATE_SUB(NOW(), INTERVAL 2 DAY));
