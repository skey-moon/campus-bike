-- 修复 avatar 字段长度问题
-- 将 avatar 从 VARCHAR(255) 改为 TEXT，支持存储 base64 编码的图片

USE campus_bike;

ALTER TABLE `user` 
MODIFY COLUMN `avatar` TEXT NULL COMMENT '用户头像（支持URL或base64）';

-- 验证修改
SHOW FULL COLUMNS FROM `user` WHERE Field = 'avatar';
