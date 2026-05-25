@echo off
title EDU System - Launcher
set ROOT=%~dp0

echo ================================================
echo   EDU System - Starting Services
echo ================================================
echo.

REM --- Check backend ---
netstat -ano | findstr ":8081" | findstr "LISTENING" >nul 2>&1
if %errorlevel% equ 0 (
    echo [WARN] Port 8081 already in use, skipping backend start.
) else (
    echo [1/2] Starting backend  ^(port 8081^)...
    start "EDU Backend :8081" cmd /k "cd /d "%ROOT%backend" && java -jar target\edu-quality-system-1.0.0.jar"
)

REM --- Check frontend ---
netstat -ano | findstr ":3000" | findstr "LISTENING" >nul 2>&1
if %errorlevel% equ 0 (
    echo [2/2] Port 3000 already in use, skipping frontend start.
) else (
    echo [2/2] Starting frontend ^(port 3000^)...
    start "EDU Frontend :3000" cmd /k "cd /d "%ROOT%frontend" && npm run dev"
)

echo.
echo ================================================
echo   Backend  : http://localhost:8081
echo   Frontend : http://localhost:3000
echo.
echo   Accounts : admin/123456  teacher1/123456
echo              2022001/123456  supervisor1/123456
echo ================================================
echo.
echo  Both service windows are open separately.
echo  Press any key to close this launcher window.
pause >nul
