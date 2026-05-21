@echo off
REM ============================================================================
REM Script Name: 1-start-nameserver-fixed.bat
REM Description: Start RocketMQ NameServer with G1GC (Java 17+ compatible)
REM 
REM Usage: Double-click to run this script
REM 
REM Dependencies:
REM   - Java JDK 17 or higher
REM   - RocketMQ 4.9.5 (D:\rocketmq-all-4.9.5-bin-release)
REM 
REM Notes:
REM   - NameServer will start on port 9876
REM   - Uses G1GC instead of CMS (compatible with Java 17+)
REM   - Keep this window open while NameServer is running
REM 
REM Last Updated: 2024-05-21
REM ============================================================================

chcp 65001 >nul
echo ========================================
echo Starting RocketMQ NameServer (Fixed)
echo ========================================
echo.

REM Check if RocketMQ folder exists
if not exist "D:\rocketmq-all-4.9.5-bin-release" (
    echo [ERROR] RocketMQ folder not found: D:\rocketmq-all-4.9.5-bin-release
    pause
    exit /b 1
)

REM Set environment variables
set ROCKETMQ_HOME=D:\rocketmq-all-4.9.5-bin-release
set NAMESRV_ADDR=localhost:9876
set BASE_DIR=D:\rocketmq-all-4.9.5-bin-release

echo [INFO] RocketMQ Home: %ROCKETMQ_HOME%
echo [INFO] NameServer Address: %NAMESRV_ADDR%
echo [INFO] Starting NameServer with G1GC...
echo.

REM Set classpath
set CLASSPATH=.;%BASE_DIR%\conf;%BASE_DIR%\lib\*

REM Set JAVA options with G1GC (compatible with newer Java versions)
set JAVA_OPT=-server -Xms512m -Xmx512m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=320m
set JAVA_OPT=%JAVA_OPT% -XX:+UseG1GC
set JAVA_OPT=%JAVA_OPT% -XX:-OmitStackTraceInFastThrow
set JAVA_OPT=%JAVA_OPT% -cp "%CLASSPATH%"

echo [INFO] JAVA_OPT: %JAVA_OPT%
echo.

REM Start NameServer
java %JAVA_OPT% org.apache.rocketmq.namesrv.NamesrvStartup

if errorlevel 1 (
    echo.
    echo [ERROR] NameServer startup failed!
    echo Please check if Java is installed correctly.
    echo.
)

pause
