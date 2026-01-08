@echo off
chcp 65001 >nul 2>&1
REM Insurance Compliance System - Backend Services Startup Script

REM Switch to project root directory
cd /d %~dp0..
set PROJECT_ROOT=%CD%

REM Check if backend directory exists
if not exist "%PROJECT_ROOT%\backend" (
    echo Error: backend directory not found!
    echo Current directory: %PROJECT_ROOT%
    pause
    exit /b 1
)

echo ==========================================
echo Backend Services Startup Script
echo ==========================================
echo.
echo Project Root: %PROJECT_ROOT%
echo.

REM Create logs directory
if not exist "%PROJECT_ROOT%\logs" mkdir "%PROJECT_ROOT%\logs"

echo Starting backend services...
echo.

REM Start Regulation Service (Port 8081)
echo [1/4] Starting Regulation Service (Port 8081)...
start "RegulationService-8081" cmd /k "cd /d %PROJECT_ROOT%\backend\regulation-service && mvn spring-boot:run"

timeout /t 5 /nobreak >nul

REM Start Parsing Service (Port 8082)
echo [2/4] Starting Parsing Service (Port 8082)...
start "ParsingService-8082" cmd /k "cd /d %PROJECT_ROOT%\backend\parsing-service && mvn spring-boot:run"

timeout /t 5 /nobreak >nul

REM Start Rule Engine Service (Port 8083)
echo [3/4] Starting Rule Engine Service (Port 8083)...
start "RuleEngineService-8083" cmd /k "cd /d %PROJECT_ROOT%\backend\rule-engine-service && mvn spring-boot:run"

timeout /t 5 /nobreak >nul

REM Start Compliance Service (Port 8084)
echo [4/4] Starting Compliance Service (Port 8084)...
start "ComplianceService-8084" cmd /k "cd /d %PROJECT_ROOT%\backend\compliance-service && mvn spring-boot:run"

echo.
echo ==========================================
echo All backend services started!
echo ==========================================
echo.
echo Service URLs:
echo   Regulation Service: http://localhost:8081/api/v1
echo   Parsing Service: http://localhost:8082/api/v1
echo   Rule Engine Service: http://localhost:8083/api/v1
echo   Compliance Service: http://localhost:8084/api/v1
echo.
echo Note: Each service runs in a separate window
echo       Close the window to stop the service
echo.
echo ==========================================
pause
