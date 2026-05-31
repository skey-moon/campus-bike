# 校园共享单车服务管理系统

> 一个完整的校园共享单车管理解决方案，包括用户端、管理员端和后端管理系统。基于 Spring Boot + Vue 3 开发，支持一键启动。

## 🚀 快速开始

### ⭐ 一键启动（推荐）

#### Windows 用户
1. 确保已安装：Java 8+、Maven、Node.js、MySQL 8.0+
2. 在项目根目录右键 → PowerShell 打开
3. 运行命令：
   \\\powershell
   .\启动.ps1
   \\\

#### Mac / Linux 用户
1. 确保已安装：Java 8+、Maven、Node.js、MySQL 8.0+
2. 打开终端，进入项目根目录
3. 赋予执行权限：
   \\\ash
   chmod +x 启动.sh
   \\\
4. 运行启动脚本：
   \\\ash
   ./启动.sh
   \\\

脚本会自动：
- ✅ 检查系统环境
- ✅ 创建数据库和用户（如果需要 root 权限会提示输入）
- ✅ 导入数据库 schema
- ✅ 启动后端服务（Spring Boot）
- ✅ 启动前端开发服务器（Vite）
- ✅ 打开浏览器访问应用

> 提示：如果 MySQL root 需要密码，脚本会交互式提示（输入时不会回显）；也可使用 `-SkipDB` 跳过数据库初始化。

---

## 🌐 访问应用

启动完成后，访问：

| 应用 | 地址 | 说明 |
|-----|------|------|
| 首页 | http://localhost:5173 | 主页、租车、订单等 |
| 管理后台 | http://localhost:5173/admin-dashboard | 需要管理员账号 |
| 后端 API | http://localhost:8080 | RESTful API |

---

## 👤 测试账号

| 角色 | 用户名 | 密码 |
|-----|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | user1 | user123 |
| 普通用户 | user2 | user123 |

---

## 📞 技术栈

- **后端**：Spring Boot 2.7.18、Spring Data JPA、MySQL 8.0
- **前端**：Vue 3、TypeScript、Tailwind CSS、Vite
- **数据库**：MySQL 8.0（utf8mb4）
- **认证**：Token-based

---

**祝你使用愉快！** 🎉
