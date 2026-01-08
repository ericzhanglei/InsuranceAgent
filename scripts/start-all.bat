@echo off
REM 保险公司风控合规系统 - Windows启动脚本

echo ==========================================
echo 保险公司风控合规系统 - 启动脚本
echo ==========================================

REM 创建日志目录
if not exist logs mkdir logs

REM 启动法规知识库服务
echo 启动法规知识库服务（端口8081）...
start "法规知识库服务" cmd /k "cd backend\regulation-service && mvn spring-boot:run"

timeout /t 10 /nobreak >nul

REM 启动文档解析服务
echo 启动文档解析服务（端口8082）...
start "文档解析服务" cmd /k "cd backend\parsing-service && mvn spring-boot:run"

timeout /t 10 /nobreak >nul

REM 启动规则引擎服务
echo 启动规则引擎服务（端口8083）...
start "规则引擎服务" cmd /k "cd backend\rule-engine-service && mvn spring-boot:run"

timeout /t 10 /nobreak >nul

REM 启动合规检查服务
echo 启动合规检查服务（端口8084）...
start "合规检查服务" cmd /k "cd backend\compliance-service && mvn spring-boot:run"

timeout /t 10 /nobreak >nul

REM 启动AI服务
echo 启动AI服务（端口8000）...
start "AI服务" cmd /k "cd ai-service && python main.py"

timeout /t 10 /nobreak >nul

REM 启动前端
echo 启动前端服务（端口3002）...
start "前端服务" cmd /k "cd frontend && npm run dev"

echo.
echo ==========================================
echo 所有服务已启动！
echo ==========================================
echo.
echo 服务地址：
echo   前端：http://localhost:3002
echo   法规知识库服务：http://localhost:8081
echo   文档解析服务：http://localhost:8082
echo   规则引擎服务：http://localhost:8083
echo   合规检查服务：http://localhost:8084
echo   AI服务：http://localhost:8000
echo.
echo ==========================================
pause

