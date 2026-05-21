@echo off
REM ============================================================================
REM Script Name: 0-start-nacos.bat
REM Description: Start Nacos server in standalone mode
REM 
REM Usage: Double-click to run this script
REM 
REM Dependencies:
REM   - Java JDK 8 or higher
REM   - Nacos Server (D:\nacos or D:\nacos\nacos)
REM 
REM Notes:
REM   - Nacos will start on port 8848
REM   - Access console at: http://localhost:8848/nacos
REM   - Default credentials: nacos/nacos
REM 
REM Last Updated: 2024-05-21
REM ============================================================================

chcp 65001 >nul
echo ========================================
echo Starting Nacos...
echo ========================================
echo.

REM Check Nacos folder (try both paths)
if exist "D:\nacos\nacos\bin\startup.cmd" (
    set NACOS_PATH=D:\nacos\nacos\bin
    echo [INFO] Found Nacos at: D:\nacos\nacos
) else if exist "D:\nacos\bin\startup.cmd" (
    set NACOS_PATH=D:\nacos\bin
    echo [INFO] Found Nacos at: D:\nacos
) else (
    echo [ERROR] Nacos startup.cmd not found!
    echo Please check Nacos installation path!
    echo.
    pause
    exit /b 1
)

echo [INFO] Starting Nacos...
echo.

cd /d %NACOS_PATH%
call startup.cmd -m standalone

if errorlevel 1 (
    echo.
    echo [ERROR] Nacos startup failed!
    echo Please check Java and Nacos installation!
    echo.
)

pause
