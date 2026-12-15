@echo off
setlocal EnableDelayedExpansion
set "APP_DIR=%~dp0"
cd /d "%APP_DIR%"

set "USE_OS_SERVICE=false"
set "SERVICE_NAME=ezScrum"
if exist "server.conf" (
    for /f "usebackq tokens=1,* delims==" %%A in ("server.conf") do (
        set "K=%%A"
        if not "!K:~0,1!"=="#" (
            if /i "!K!"=="USE_OS_SERVICE" set "USE_OS_SERVICE=%%B"
            if /i "!K!"=="SERVICE_NAME" set "SERVICE_NAME=%%B"
        )
    )
)

if /i "%USE_OS_SERVICE%"=="true" (
    sc query "%SERVICE_NAME%" >nul 2>&1
    if not errorlevel 1 (
        sc query "%SERVICE_NAME%" | find /i "STOPPED" >nul
        if not errorlevel 1 (
            echo [INFO] ezScrum Windows Service "%SERVICE_NAME%" is already stopped.
            exit /b 0
        )
        echo Stopping ezScrum Windows Service "%SERVICE_NAME%"...
        net stop "%SERVICE_NAME%"
        if errorlevel 1 (
            echo [ERROR] Failed to stop Windows Service "%SERVICE_NAME%". Please run stop.bat as Administrator.
            exit /b 1
        )
        echo [OK] ezScrum Windows Service "%SERVICE_NAME%" stopped.
        exit /b 0
    )
)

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
