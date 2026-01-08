@echo off
chcp 65001 >nul 2>&1
echo ==========================================
echo 检查规则引擎服务状态
echo ==========================================
echo.

echo 1. 检查端口8083是否在监听...
netstat -ano | findstr :8083

if %errorlevel% equ 0 (
    echo [OK] 端口8083正在使用中
    echo.
    echo 2. 尝试访问服务健康检查...
    curl -s -o nul -w "HTTP状态码: %%{http_code}\n" http://localhost:8083/api/v1/rules?page=0^&size=1
    if %errorlevel% equ 0 (
        echo [OK] 服务响应正常
    ) else (
        echo [WARN] 服务可能未完全启动
    )
) else (
    echo [ERROR] 端口8083未在监听
    echo.
    echo 请检查：
    echo 1. 规则引擎服务是否已启动
    echo 2. 服务是否在正确的端口（8083）上运行
    echo 3. 查看服务日志确认启动状态
)

echo.
echo ==========================================
pause
