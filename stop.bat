@echo off
setlocal EnableDelayedExpansion
title EDU System - Stop

echo ================================================
echo   EDU System - Stopping Services
echo ================================================
echo.

REM --- Stop backend (port 8081) ---
echo [1/2] Stopping backend  ^(port 8081^)...
set LAST_PID=0
set FOUND=0
for /f "tokens=5" %%p in ('netstat -ano ^| findstr ":8081" ^| findstr "LISTENING"') do (
    if not "%%p"=="!LAST_PID!" (
        taskkill /PID %%p /F >nul 2>&1
        echo        Killed PID %%p  [OK]
        set LAST_PID=%%p
        set FOUND=1
    )
)
if %FOUND%==0 echo        Not running.

REM --- Stop frontend (port 3000) ---
echo [2/2] Stopping frontend ^(port 3000^)...
set LAST_PID=0
set FOUND=0
for /f "tokens=5" %%p in ('netstat -ano ^| findstr ":3000" ^| findstr "LISTENING"') do (
    if not "%%p"=="!LAST_PID!" (
        taskkill /PID %%p /F >nul 2>&1
        echo        Killed PID %%p  [OK]
        set LAST_PID=%%p
        set FOUND=1
    )
)
if %FOUND%==0 echo        Not running.

echo.
echo ================================================
echo   All services stopped.
echo   Press any key to close this window.
echo ================================================
echo.
pause >nul
