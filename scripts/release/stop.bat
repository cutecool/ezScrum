@echo off
setlocal EnableDelayedExpansion
set "APP_DIR=%~dp0"
cd /d "%APP_DIR%"

if not exist "ezscrum.pid" (
    echo [INFO] ezscrum.pid not found. ezScrum does not appear to be running.
    exit /b 0
)

set /p PID=<"ezscrum.pid"
if "%PID%"=="" (
    del /f /q "ezscrum.pid" >nul 2>&1
    echo [INFO] Empty PID file removed.
    exit /b 0
)

echo Stopping ezScrum ^(PID %PID%^)...
taskkill /PID %PID% /T /F >nul 2>&1
if errorlevel 1 (
    echo [WARN] Process %PID% was not running or could not be stopped.
) else (
    echo [OK] ezScrum ^(PID %PID%^) stopped.
)
del /f /q "ezscrum.pid" >nul 2>&1
exit /b 0
