@echo off
echo ========================================
echo 检查合规检查服务状态
echo ========================================
echo.

echo 1. 检查端口8084是否被占用...
netstat -ano | findstr :8084
if %errorlevel% == 0 (
    echo [✓] 服务正在运行（端口8084）
) else (
    echo [✗] 服务未运行（端口8084未被占用）
)
echo.

echo 2. 测试接口可用性...
echo.
echo 测试 GET /api/v1/compliance/tasks/all
curl -X GET "http://localhost:8084/api/v1/compliance/tasks/all" -H "Accept: application/json" 2>nul
if %errorlevel% == 0 (
    echo [✓] 接口可用
) else (
    echo [✗] 接口不可用（可能服务未启动或未重启）
)
echo.

echo 3. 检查服务日志...
echo 如果服务在运行，请查看日志文件或IDE控制台
echo.
pause


