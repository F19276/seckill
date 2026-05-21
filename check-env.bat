@echo off
REM ============================================================================
REM Script Name: check-env.bat
REM Description: Check development environment for required dependencies
REM 
REM Usage: Double-click to run this script
REM 
REM Checks:
REM   1. Java JDK installation
REM   2. RocketMQ folder and scripts
REM   3. Nacos folder and scripts
REM 
REM Notes:
REM   - Run this script if you encounter startup issues
REM   - All checks should pass before starting the application
REM 
REM Last Updated: 2024-05-21
REM ============================================================================

chcp 65001 >nul
echo ========================================
echo Environment Check
echo ========================================
echo.

echo [1/3] Checking Java...
java -version
if errorlevel 1 (
    echo [ERROR] Java not found or not in PATH!
    echo Please install JDK 8 or higher first!
    echo.
) else (
    echo [OK] Java is installed!
    echo.
)

echo [2/3] Checking RocketMQ folder...
if exist "D:\rocketmq-all-4.9.5-bin-release" (
    echo [OK] RocketMQ folder exists: D:\rocketmq-all-4.9.5-bin-release
    dir "D:\rocketmq-all-4.9.5-bin-release\bin\mqnamesrv.cmd" >nul 2>&1
    if not errorlevel 1 (
        echo [OK] mqnamesrv.cmd found
    ) else (
        echo [ERROR] mqnamesrv.cmd NOT found
    )
    dir "D:\rocketmq-all-4.9.5-bin-release\bin\mqbroker.cmd" >nul 2>&1
    if not errorlevel 1 (
        echo [OK] mqbroker.cmd found
    ) else (
        echo [ERROR] mqbroker.cmd NOT found
    )
) else (
    echo [ERROR] RocketMQ folder NOT found: D:\rocketmq-all-4.9.5-bin-release
    echo Please confirm where RocketMQ is unzipped!
)
echo.

echo [3/3] Checking Nacos folder...
if exist "D:\nacos\nacos" (
    echo [OK] Nacos folder exists: D:\nacos\nacos
    if exist "D:\nacos\nacos\bin\startup.cmd" (
        echo [OK] startup.cmd found
    ) else (
        echo [ERROR] startup.cmd NOT found
    )
) else (
    echo [ERROR] Nacos folder NOT found: D:\nacos\nacos
    echo Please confirm where Nacos is unzipped!
)
echo.

echo ========================================
echo Check complete!
echo ========================================
echo.
pause
