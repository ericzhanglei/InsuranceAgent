@echo off
chcp 65001 >nul 2>&1
echo ==========================================
echo 规则引擎服务超时问题诊断
echo ==========================================
echo.

echo [1] 检查服务进程...
tasklist | findstr 24412
if %errorlevel% equ 0 (
    echo [OK] 服务进程正在运行 (PID: 24412)
) else (
    echo [ERROR] 服务进程未找到
    goto :end
)

echo.
echo [2] 检查端口监听...
netstat -ano | findstr :8083 | findstr LISTENING
if %errorlevel% equ 0 (
    echo [OK] 端口8083正在监听
) else (
    echo [ERROR] 端口8083未在监听
    goto :end
)

echo.
echo [3] 检查MySQL服务...
sc query MySQL80 | findstr RUNNING
if %errorlevel% equ 0 (
    echo [OK] MySQL服务正在运行
) else (
    echo [WARN] MySQL服务可能未运行
)

echo.
echo [4] 检查数据库连接...
echo 尝试连接数据库...
mysql -u root -pmysql -e "SELECT COUNT(*) as rule_count FROM insurance_compliance.rules WHERE status='ACTIVE';" 2>nul
if %errorlevel% equ 0 (
    echo [OK] 数据库连接正常
) else (
    echo [ERROR] 数据库连接失败
)

echo.
echo [5] 检查服务日志（最近20行）...
echo 请查看规则引擎服务的日志文件，查找以下内容：
echo   - 数据库连接错误
echo   - 查询超时
echo   - 异常堆栈信息
echo.
echo 日志文件通常在：
echo   backend\rule-engine-service\logs\ 目录
echo   或控制台输出

echo.
echo [6] 建议的解决方案：
echo   1. 检查后端服务日志，查看是否有数据库查询超时
echo   2. 检查数据库是否有大量数据导致查询慢
echo   3. 检查数据库索引是否正常
echo   4. 重启规则引擎服务
echo   5. 检查网络连接和防火墙设置

:end
echo.
echo ==========================================
pause


