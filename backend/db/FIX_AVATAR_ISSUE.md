# 数据库修复说明

## 问题
更新个人签名时出现500错误：`Data too long for column 'avatar'`

## 原因
数据库的`avatar`字段定义为`VARCHAR(255)`，无法存储base64编码的图片数据（通常几十KB到几百KB）

## 解决方案

### 方法1：使用MySQL命令行（推荐）

1. 打开MySQL命令行：
```bash
mysql -u campus -p
```

2. 输入密码：`campus_pw`

3. 执行以下SQL：
```sql
USE campus_bike;
ALTER TABLE user MODIFY COLUMN avatar TEXT NULL;
SHOW FULL COLUMNS FROM user WHERE Field = 'avatar';
```

4. 退出MySQL：
```sql
EXIT;
```

### 方法2：使用Navicat或其他GUI工具

1. 连接到数据库 `campus_bike`
2. 找到`user`表
3. 修改`avatar`字段：
   - 类型：从 `VARCHAR(255)` 改为 `TEXT`
   - 可空：是
4. 保存修改

### 验证修复

修改完成后，重新尝试上传头像，应该不会再报错。

## 其他建议

如果想避免存储大量base64数据，可以考虑：
1. 使用图片URL而不是base64
2. 在前端压缩图片再上传
3. 限制上传图片的大小（如100KB以内）
