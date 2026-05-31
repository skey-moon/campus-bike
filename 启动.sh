#!/bin/bash
# ============================================================================
# 校园共享单车管理系统 - 一键启动脚本（Linux/Mac）
# ============================================================================
# 功能：自动初始化数据库、启动后端和前端服务
# 使用：./启动.sh 或 bash 启动.sh
# ============================================================================

set -e  # 遇到错误立即退出

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

# 配置参数
MYSQL_USER="campus"
MYSQL_PASS="campus_pw"
MYSQL_ROOT="root"
DB_NAME="campus_bike"
DB_HOST="localhost"
DB_PORT="3306"
BACKEND_PORT="8080"
FRONTEND_PORT="5173"
SKIP_DB="${1:---no-skip}"

# 日志输出函数
write_title() {
    echo -e "\n${CYAN}>> $1${NC}\n"
}

write_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

write_warn() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

write_error() {
    echo -e "${RED}✗ $1${NC}"
}

# ============================================================================
# 前置检查
# ============================================================================
write_title "系统环境检查"

# 检查Java
printf "检查 Java... "
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | grep -i version | head -n 1)
    write_success "Java found: $JAVA_VERSION"
else
    write_error "Java not found! Please install Java 8+"
    exit 1
fi

# 检查Maven
printf "检查 Maven... "
if command -v mvn &> /dev/null; then
    write_success "Maven found"
else
    write_error "Maven not found! Please install Maven"
    exit 1
fi

# 检查Node.js
printf "检查 Node.js... "
if command -v node &> /dev/null; then
    NODE_VERSION=$(node --version)
    write_success "Node.js found: $NODE_VERSION"
else
    write_error "Node.js not found! Please install Node.js"
    exit 1
fi

# 检查MySQL
printf "检查 MySQL... "
if command -v mysql &> /dev/null; then
    MYSQL_VERSION=$(mysql --version 2>&1)
    write_success "MySQL found: $MYSQL_VERSION"
else
    write_error "MySQL not found! Please install MySQL 8.0+"
    exit 1
fi

# ============================================================================
# 数据库初始化
# ============================================================================
if [ "$SKIP_DB" = "--skip-db" ]; then
    write_warn "跳过数据库初始化"
else
    write_title "数据库初始化"
    
    # 检查数据库是否存在
    # 先检测 root 是否可无密码登录；若被拒绝则交互式读取 root 密码（回车跳过）
    if mysql -u "$MYSQL_ROOT" -e "SELECT 1;" 2>&1 | grep -q "Access denied"; then
        read -s -p "检测到 root 需要密码。请输入 MySQL root 密码（回车跳过）: " ROOT_PASS
        echo
        if [ -n "$ROOT_PASS" ]; then
            export MYSQL_PWD="$ROOT_PASS"
        fi
    fi

    DB_CHECK=$(mysql -u "$MYSQL_ROOT" -e "SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME='$DB_NAME';" 2>/dev/null | grep -c "$DB_NAME" || true)

    if [ "$DB_CHECK" -gt 0 ]; then
        write_warn "数据库已存在，跳过初始化"
    else
        if [ -z "$MYSQL_PWD" ]; then
            write_error "无法以 root 创建数据库（未提供 root 密码）。请手动创建数据库或重新运行脚本并提供 root 密码。"
            exit 1
        fi

        printf "创建数据库和用户... "
        
        # 创建数据库和用户
        mysql -u "$MYSQL_ROOT" <<EOF
CREATE DATABASE IF NOT EXISTS $DB_NAME CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS '$MYSQL_USER'@'localhost' IDENTIFIED BY '$MYSQL_PASS';
GRANT ALL PRIVILEGES ON $DB_NAME.* TO '$MYSQL_USER'@'localhost';
FLUSH PRIVILEGES;
EOF
        write_success "数据库和用户创建完成"
        
        # 导入schema
        printf "导入数据库schema... "
        SCHEMA_FILE="$SCRIPT_DIR/backend/src/main/resources/schema.sql"
        
        if [ ! -f "$SCHEMA_FILE" ]; then
            write_error "schema.sql not found at $SCHEMA_FILE"
            exit 1
        fi
        
        mysql -u "$MYSQL_USER" -p"$MYSQL_PASS" "$DB_NAME" < "$SCHEMA_FILE"
        write_success "Schema导入完成"

        # 清理敏感环境变量
        unset MYSQL_PWD
    fi
fi

# ============================================================================
# 启动后端服务
# ============================================================================
write_title "启动后端服务 (Spring Boot)"

cd "$SCRIPT_DIR/backend"

echo "后端启动中，请稍候..."
echo "日志位置: backend/开发运行.log"
echo ""

# 后台启动Maven
mvn spring-boot:run > 开发运行.log 2>&1 &
BACKEND_PID=$!

write_success "后端进程已启动 (PID: $BACKEND_PID)"

# ============================================================================
# 启动前端服务
# ============================================================================
write_title "启动前端服务 (Vite + Vue)"

cd "$SCRIPT_DIR/frontend"

# 检查node_modules
if [ ! -d "node_modules" ]; then
    printf "安装前端依赖... "
    npm install > /dev/null 2>&1
    write_success "依赖安装完成"
fi

echo "前端启动中，请稍候..."
echo "日志位置: frontend/开发运行.log"
echo ""

# 后台启动Vite
npm run dev > 开发运行.log 2>&1 &
FRONTEND_PID=$!

write_success "前端进程已启动 (PID: $FRONTEND_PID)"

# ============================================================================
# 等待服务启动
# ============================================================================
write_title "等待服务启动"

BACKEND_READY=false
FRONTEND_READY=false
TIMEOUT=60
ELAPSED=0

printf "等待后端服务就绪... "
while [ "$ELAPSED" -lt "$TIMEOUT" ] && [ "$BACKEND_READY" = false ]; do
    if curl -s "http://localhost:$BACKEND_PORT/api/public/statistics" > /dev/null 2>&1; then
        BACKEND_READY=true
        write_success "后端服务就绪"
    else
        sleep 2
        ELAPSED=$((ELAPSED + 2))
        printf "."
    fi
done

if [ "$BACKEND_READY" = false ]; then
    write_error "后端服务启动超时！请手动检查: http://localhost:$BACKEND_PORT"
fi

printf "等待前端服务就绪... "
ELAPSED=0
while [ "$ELAPSED" -lt "$TIMEOUT" ] && [ "$FRONTEND_READY" = false ]; do
    if curl -s "http://localhost:$FRONTEND_PORT" > /dev/null 2>&1; then
        FRONTEND_READY=true
        write_success "前端服务就绪"
    else
        sleep 2
        ELAPSED=$((ELAPSED + 2))
        printf "."
    fi
done

if [ "$FRONTEND_READY" = false ]; then
    write_error "前端服务启动超时！请手动检查: http://localhost:$FRONTEND_PORT"
fi

# ============================================================================
# 启动成功
# ============================================================================
write_title "启动完成！"

cat << "EOF"
╔════════════════════════════════════════════════════════════════╗
║          校园共享单车管理系统 - 一键启动成功！                ║
╚════════════════════════════════════════════════════════════════╝

🌐 访问地址：
   - 首页: http://localhost:5173
   - 管理员登录: http://localhost:5173/login
   - 后端API: http://localhost:8080

👤 测试账号：
   - 用户名: admin
   - 密码: admin123

📋 其他用户:
   - user1 (密码: user123)
   - user2 (密码: user123)

📁 项目文件:
   - 后端: backend/
   - 前端: frontend/
   - 数据库: MySQL campus_bike

⚠️  重要提示:
   1. 保持此窗口打开（关闭即停止服务）
   2. 如遇问题，查看 backend/开发运行.log 和 frontend/开发运行.log
   3. 停止服务：按 Ctrl+C（会自动关闭所有进程）

EOF

echo -e "${YELLOW}按 Ctrl+C 停止所有服务...${NC}"

# 自动打开浏览器（仅Mac）
if [[ "$OSTYPE" == "darwin"* ]]; then
    open "http://localhost:5173"
fi

# ============================================================================
# 信号处理与清理
# ============================================================================
trap 'cleanup' EXIT INT TERM

cleanup() {
    echo -e "\n\n${YELLOW}停止服务...${NC}"
    
    # 停止后端和前端进程
    kill "$BACKEND_PID" 2>/dev/null || true
    kill "$FRONTEND_PID" 2>/dev/null || true
    
    write_success "所有服务已停止"
    exit 0
}

# 保持脚本运行
wait
