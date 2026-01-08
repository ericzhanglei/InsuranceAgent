@echo off
REM 保险公司风控合规系统 - 后端服务停止脚本
REM 停止所有后端微服务

echo ==========================================
echo 保险公司风控合规系统 - 后端服务停止脚本
echo ==========================================
echo.

echo 正在停止后端服务...
echo.

REM 停止法规知识库服务（端口8081）
echo [1/4] 停止法规知识库服务（端口8081）...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :8081 ^| findstr LISTENING') do (
    echo 正在停止进程 PID: %%a
    taskkill /F /PID %%a >nul 2>&1
)

timeout /t 2 /nobreak >nul

REM 停止文档解析服务（端口8082）
echo [2/4] 停止文档解析服务（端口8082）...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :8082 ^| findstr LISTENING') do (
    echo 正在停止进程 PID: %%a
    taskkill /F /PID %%a >nul 2>&1
)

timeout /t 2 /nobreak >nul

REM 停止规则引擎服务（端口8083）
echo [3/4] 停止规则引擎服务（端口8083）...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :8083 ^| findstr LISTENING') do (
    echo 正在停止进程 PID: %%a
    taskkill /F /PID %%a >nul 2>&1
)

timeout /t 2 /nobreak >nul

REM 停止合规检查服务（端口8084）
echo [4/4] 停止合规检查服务（端口8084）...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :8084 ^| findstr LISTENING') do (
    echo 正在停止进程 PID: %%a
    taskkill /F /PID %%a >nul 2>&1
)

echo.
echo ==========================================
echo 所有后端服务已停止！
echo ==========================================
echo.
pause


