@echo off
echo ================================================
echo   Hospital Management System - Build Script
echo ================================================

where javac >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: 'javac' not found. Please install JDK 17+.
    echo   Download from: https://adoptium.net
    pause
    exit /b 1
)

echo [1/3] Cleaning previous build...
if exist out rmdir /s /q out
mkdir out

echo [2/3] Compiling sources...
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt

if %ERRORLEVEL% NEQ 0 (
    echo COMPILATION FAILED. Check errors above.
    pause
    exit /b 1
)

echo [3/3] Build successful! Launching HMS...

REM Check for Java 24 runtime
set JAVA24_PATH="C:\Program Files\Java\jdk-24\bin\java.exe"
if not exist %JAVA24_PATH% (
    echo WARNING: Java 24 not found at expected location.
    echo   Trying system default java...
    set JAVA_CMD=java
) else (
    set JAVA_CMD=%JAVA24_PATH%
)

echo.
echo Default Login Credentials:
echo   Admin:   admin    / admin123
echo   Doctor:  drsmith  / doc123
echo   Doctor:  drpatel  / doc456
echo   Patient: patient1 / pat123
echo.

%JAVA_CMD% -cp out com.hms.Main
pause
