@echo off
setlocal
cd /d "%~dp0"
if not exist ezscrum-backend.pid (
    echo ezscrum-backend.pid not found.
    exit /b 0
)
set /p PID=<ezscrum-backend.pid
echo Stopping ezScrum Backend PID %PID% ...
taskkill /PID %PID% /F >nul 2>&1
del /f /q ezscrum-backend.pid >nul 2>&1
echo Stopped.
endlocal