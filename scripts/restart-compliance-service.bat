@echo off
echo ========================================
echo 重启合规检查服务（端口8084）
echo ========================================
echo.

echo 1. 检查服务是否在运行...
netstat -ano | findstr :8084
if %errorlevel% == 0 (
    echo 服务正在运行，需要先停止
    echo 请手动停止服务（在IDE中停止，或使用任务管理器结束进程）
    echo.
    pause
)

echo.
echo 2. 编译服务...
cd backend\compliance-service
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo 编译失败！
    pause
    exit /b 1
)

echo.
echo 3. 启动服务...
echo 请在新的命令行窗口中运行以下命令：
echo.
echo cd backend\compliance-service
echo java -jar target\compliance-service-*.jar
echo.
echo 或者直接在IDE中启动 ComplianceServiceApplication
echo.
pause


