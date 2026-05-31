# 校园共享单车管理系统 - 一键启动脚本（Windows 增强版）
# 使用: .\启动-简化.ps1
# 参数: -SkipDB 跳过数据库初始化
#      -CleanFrontend 清理前端依赖重新安装
#      -Debug 显示详细调试日志

param(
    [switch]$SkipDB = $false,
    [switch]$CleanFrontend = $false,
    [switch]$Debug = $false
)

$ErrorActionPreference = "Continue"
$InformationPreference = "Continue"

$Green = 'Green'
$Yellow = 'Yellow'
$Red = 'Red'
$Cyan = 'Cyan'
$Magenta = 'Magenta'

function Write-Title { param($msg); Write-Host "`n>>> $msg`n" -ForegroundColor $Cyan -BackgroundColor Black }
function Write-Success { param($msg); Write-Host "  [✓] $msg" -ForegroundColor $Green }
function Write-Warn { param($msg); Write-Host "  [⚠] $msg" -ForegroundColor $Yellow }
function Write-Error_ { param($msg); Write-Host "  [✗] $msg" -ForegroundColor $Red }
function Write-Info { param($msg); Write-Host "  [•] $msg" -ForegroundColor $Cyan }
function Write-Debug_ { param($msg); if ($Debug) { Write-Host "  [D] $msg" -ForegroundColor $Magenta } }

$SCRIPT_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path
$MYSQL_USER = "campus"
$MYSQL_PASS = "campus_pw"
$MYSQL_ROOT = "root"
$DB_NAME = "campus_bike"
$BACKEND_PORT = 8080
$FRONTEND_PORT = 5173

# 全局进程ID列表，用于清理
$PROCESSES = @()

function Cleanup {
    param([string]$Reason = "")
    Write-Title "清理资源"
    if ($Reason) { Write-Info $Reason }
    
    foreach ($proc in $PROCESSES) {
        try {
            $p = Get-Process -Id $proc -ErrorAction SilentlyContinue
            if ($p) {
                Write-Info "停止进程 $($p.ProcessName) (PID: $proc)"
                Stop-Process -Id $proc -Force -ErrorAction SilentlyContinue
            }
        } catch { }
    }
    
    Write-Success "清理完成"
}

trap {
    Write-Error_ "发生意外错误: $_"
    Cleanup "脚本被中断"
    exit 1
}

# ============================================================================
# 系统环境检查
# ============================================================================
Write-Title "系统环境检查"

$checksPass = $true

# Java检查
Write-Host "  检查 Java..." -NoNewline
try {
    $javaVersion = java -version 2>&1 | Select-String "version|openjdk"
    if ($javaVersion) {
        Write-Success "Java 找到"
        Write-Debug_ "版本: $javaVersion"
    } else {
        Write-Error_ "Java 版本信息获取失败"
        $checksPass = $false
    }
} catch {
    Write-Error_ "Java 未找到"
    $checksPass = $false
}

# Maven检查
Write-Host "  检查 Maven..." -NoNewline
try {
    $mvnVersion = mvn --version 2>&1 | Select-String "Apache Maven"
    if ($mvnVersion) {
        Write-Success "Maven 找到"
        Write-Debug_ "版本: $mvnVersion"
    } else {
        Write-Error_ "Maven 版本信息获取失败"
        $checksPass = $false
    }
} catch {
    Write-Error_ "Maven 未找到"
    $checksPass = $false
}

# Node.js检查
Write-Host "  检查 Node.js..." -NoNewline
try {
    $nodeVersion = node --version 2>&1
    if ($nodeVersion) {
        Write-Success "Node.js 找到: $nodeVersion"
        Write-Debug_ "npm 版本: $(npm --version 2>&1)"
    } else {
        Write-Error_ "Node.js 版本信息获取失败"
        $checksPass = $false
    }
} catch {
    Write-Error_ "Node.js 未找到"
    $checksPass = $false
}

# MySQL检查
Write-Host "  检查 MySQL..." -NoNewline
try {
    $mysqlVersion = mysql --version 2>&1
    if ($mysqlVersion) {
        Write-Success "MySQL 找到"
        Write-Debug_ "版本: $mysqlVersion"
    } else {
        Write-Error_ "MySQL 版本信息获取失败"
        $checksPass = $false
    }
} catch {
    Write-Error_ "MySQL 未找到"
    $checksPass = $false
}

# Git检查（可选）
Write-Host "  检查 Git..." -NoNewline
try {
    $gitVersion = git --version 2>&1
    if ($gitVersion) {
        Write-Success "Git 找到"
        Write-Debug_ "版本: $gitVersion"
    } else {
        Write-Warn "Git 未找到（非必需）"
    }
} catch {
    Write-Warn "Git 未找到（非必需）"
}

if (-not $checksPass) {
    Write-Error_ "环境检查失败，请安装所需工具"
    exit 1
}

# ============================================================================
# 等待服务启动（提高超时和重试）
# ============================================================================
Write-Title "等待服务启动"

$maxWaitTime = 120  # 增加到2分钟
$checkInterval = 3
$elapsed = 0

# 后端健康检查
Write-Host "  后端服务: " -NoNewline
$backendReady = $false
$backendChecks = 0

while ($elapsed -lt $maxWaitTime) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:$BACKEND_PORT/api/public/statistics" `
            -ErrorAction SilentlyContinue `
            -TimeoutSec 2
        
        if ($response.StatusCode -eq 200) {
            $backendReady = $true
            Write-Success "就绪 ($backendChecks 次检查)"
            break
        }
    } catch { }
    
    $backendChecks++
    Write-Host "." -NoNewline
    Start-Sleep -Seconds $checkInterval
    $elapsed += $checkInterval
}

if (-not $backendReady) {
    Write-Warn "后端启动超时（$maxWaitTime 秒）"
    Write-Info "检查日志: $backendLog"
    
    if (Test-Path $backendLog) {
        $tailLog = Get-Content $backendLog -Tail 20 -ErrorAction SilentlyContinue
        if ($tailLog) {
            Write-Host "`n最近日志:" -ForegroundColor $Yellow
            Write-Host ($tailLog -join "`n") -ForegroundColor $Yellow
        }
    }
}

# 前端健康检查
Write-Host "  前端服务: " -NoNewline
$frontendReady = $false
$frontendChecks = 0
$elapsed = 0

while ($elapsed -lt $maxWaitTime) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:$FRONTEND_PORT" `
            -ErrorAction SilentlyContinue `
            -TimeoutSec 2
        
        if ($response.StatusCode -eq 200) {
            $frontendReady = $true
            Write-Success "就绪 ($frontendChecks 次检查)"
            break
        }
    } catch { }
    
    $frontendChecks++
    Write-Host "." -NoNewline
    Start-Sleep -Seconds $checkInterval
    $elapsed += $checkInterval
}

if (-not $frontendReady) {
    Write-Warn "前端启动超时（$maxWaitTime 秒）"
    Write-Info "检查日志: $frontendLog"
    
    if (Test-Path $frontendLog) {
        $tailLog = Get-Content $frontendLog -Tail 30 -ErrorAction SilentlyContinue
        if ($tailLog) {
            Write-Host "`n最近日志:" -ForegroundColor $Yellow
            Write-Host ($tailLog -join "`n") -ForegroundColor $Yellow
        }
    }
    
    # 尝试诊断前端问题
    Write-Host "`n诊断前端问题:" -ForegroundColor $Yellow
    Write-Host "  1. 检查 package.json 是否正确" -ForegroundColor $Yellow
    Write-Host "  2. 尝试手动运行: cd frontend && npm run dev" -ForegroundColor $Yellow
    Write-Host "  3. 清理依赖: .\启动-简化.ps1 -CleanFrontend" -ForegroundColor $Yellow
}
# ============================================================================
if (-not $SkipDB) {
    Write-Title "数据库初始化"
    
    Write-Info "检查 MySQL 连接..."
    $dbCheck = mysql -u $MYSQL_ROOT -e "SELECT 1;" 2>&1
    
    if ($dbCheck -like "*Access denied*") {
        Write-Warn "MySQL root 需要密码，跳过数据库初始化"
        Write-Info "如需创建数据库，请手动执行:"
        Write-Host "  mysql -u root -p < backend\db\schema.sql" -ForegroundColor $Yellow
    } else {
        Write-Info "检查数据库是否存在..."
        $dbExists = mysql -u $MYSQL_ROOT -e "SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME='$DB_NAME';" 2>&1 | Select-String $DB_NAME
        
        if ($dbExists) {
            Write-Warn "数据库已存在，跳过创建"
        } else {
            Write-Info "创建数据库和用户..."
            
            $sqlScript = @"
CREATE DATABASE IF NOT EXISTS $DB_NAME CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS '${MYSQL_USER}'@'localhost' IDENTIFIED BY '${MYSQL_PASS}';
GRANT ALL PRIVILEGES ON ${DB_NAME}.* TO '${MYSQL_USER}'@'localhost';
FLUSH PRIVILEGES;
"@
            
            try {
                $sqlScript | mysql -u $MYSQL_ROOT 2>&1 | Out-Null
                Write-Success "数据库和用户创建完成"
            } catch {
                Write-Error_ "数据库创建失败: $_"
                exit 1
            }
            
            Write-Info "导入数据库schema..."
            $schemaFile = Join-Path $SCRIPT_DIR "backend\src\main\resources\schema.sql"
            if (Test-Path $schemaFile) {
                try {
                    Get-Content $schemaFile -Raw | mysql -u $MYSQL_USER -p$MYSQL_PASS $DB_NAME 2>&1 | Out-Null
                    Write-Success "Schema 导入完成"
                } catch {
                    Write-Error_ "Schema 导入失败: $_"
                    exit 1
                }
            } else {
                Write-Error_ "schema.sql 未找到: $schemaFile"
                exit 1
            }
        }
    }
} else {
    Write-Info "跳过数据库初始化 (-SkipDB)"
}

# ============================================================================
# 前端依赖检查和安装
# ============================================================================
Write-Title "前端依赖准备"

$frontendDir = Join-Path $SCRIPT_DIR "frontend"
$nodeModulesDir = "$frontendDir\node_modules"

if ($CleanFrontend -or -not (Test-Path $nodeModulesDir)) {
    if (Test-Path $nodeModulesDir) {
        Write-Info "清理旧的 node_modules..."
        try {
            Remove-Item -Path $nodeModulesDir -Recurse -Force
            Write-Success "已清理"
        } catch {
            Write-Error_ "清理失败: $_"
        }
    }
    
    Write-Info "安装前端依赖（这可能需要一两分钟）..."
    Push-Location $frontendDir
    
    $npmOutput = npm install 2>&1
    $npmExitCode = $LASTEXITCODE
    
    Write-Debug_ "npm install 输出：`n$npmOutput"
    
    if ($npmExitCode -ne 0) {
        Write-Error_ "npm 安装失败 (exit code: $npmExitCode)"
        Write-Error_ "输出: $npmOutput"
        Pop-Location
        Cleanup "前端依赖安装失败"
        exit 1
    }
    
    Pop-Location
    Write-Success "前端依赖安装完成"
} else {
    Write-Success "前端依赖已存在，跳过安装"
}

# ============================================================================
# 启动后端服务
# ============================================================================
Write-Title "启动后端服务 (Spring Boot 8080)"

$backendDir = Join-Path $SCRIPT_DIR "backend"
$backendLog = "$backendDir\开发运行.log"

Write-Info "启动中，日志: $backendLog"
Push-Location $backendDir

# 清理旧的 target 目录的锁定文件（如果存在）
try {
    if (Test-Path "target\*.jar") {
        Write-Debug_ "检测到已编译的 JAR，使用编译版本启动"
    }
} catch { }

$backendProcess = Start-Process -FilePath "cmd.exe" `
    -ArgumentList "/c mvn spring-boot:run 2>&1" `
    -WindowStyle Minimized `
    -PassThru `
    -RedirectStandardOutput $backendLog `
    -RedirectStandardError $backendLog

$BACKEND_PID = $backendProcess.Id
$PROCESSES += $BACKEND_PID

Write-Success "后端进程已启动 (PID: $BACKEND_PID)"
Write-Debug_ "日志位置: $backendLog"

Pop-Location

# ============================================================================
# 启动前端服务
# ============================================================================
Write-Title "启动前端服务 (Vite 5173)"

$frontendLog = "$frontendDir\开发运行.log"

Write-Info "启动中，日志: $frontendLog"

Push-Location $frontendDir

$frontendProcess = Start-Process -FilePath "cmd.exe" `
    -ArgumentList "/c npm run dev 2>&1" `
    -WindowStyle Minimized `
    -PassThru `
    -RedirectStandardOutput $frontendLog `
    -RedirectStandardError $frontendLog

$FRONTEND_PID = $frontendProcess.Id
$PROCESSES += $FRONTEND_PID

Write-Success "前端进程已启动 (PID: $FRONTEND_PID)"
Write-Debug_ "日志位置: $frontendLog"

Pop-Location

# ============================================================================
# 启动完成
# ============================================================================
Write-Title "启动信息"

Write-Host ""
Write-Host "访问地址:" -ForegroundColor $Cyan
Write-Host "  网站首页: http://localhost:5173" -ForegroundColor $Green
Write-Host "  后端API: http://localhost:8080" -ForegroundColor $Green
Write-Host ""

Write-Host "测试账号:" -ForegroundColor $Cyan
Write-Host "  admin / admin123" -ForegroundColor $Green
Write-Host "  user1 / user123" -ForegroundColor $Green
Write-Host ""

Write-Host "服务状态:" -ForegroundColor $Cyan
if ($backendReady) { Write-Success "后端已就绪" } else { Write-Error_ "后端未就绪" }
if ($frontendReady) { Write-Success "前端已就绪" } else { Write-Error_ "前端未就绪" }

Write-Host ""
Write-Host "日志位置:" -ForegroundColor $Cyan
Write-Host "  后端: $backendLog" -ForegroundColor $White
Write-Host "  前端: $frontendLog" -ForegroundColor $White
Write-Host ""

Write-Host "按 Ctrl+C 停止所有服务" -ForegroundColor $Yellow
Write-Host ""

# 打开浏览器
if ($frontendReady) {
    Start-Process "http://localhost:5173"
}

# 主循环 - 持续运行直到用户中断
try {
    while ($true) {
        # 检查进程是否还在运行
        foreach ($pid in $PROCESSES) {
            try {
                $proc = Get-Process -Id $pid -ErrorAction SilentlyContinue
                if (-not $proc) {
                    Write-Warn "进程 $pid 已停止"
                }
            } catch { }
        }
        
        Start-Sleep -Seconds 2
    }
} catch [System.OperationCanceledException] {
    Cleanup "脚本被用户中断 (Ctrl+C)"
} catch {
    Cleanup "发生错误: $_"
    exit 1
}
