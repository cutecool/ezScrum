@echo off
setlocal EnableDelayedExpansion
set "APP_DIR=%~dp0"
cd /d "%APP_DIR%"

set "SERVICE_NAME=ezScrum"
if exist "server.conf" (
    for /f "usebackq tokens=1,* delims==" %%A in ("server.conf") do (
        set "K=%%A"
        if not "!K:~0,1!"=="#" (
            if /i "!K!"=="SERVICE_NAME" set "SERVICE_NAME=%%B"
        )
    )
)
if not "%~1"=="" set "SERVICE_NAME=%~1"

net session >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Administrator privileges are required to uninstall Windows Service "%SERVICE_NAME%".
    echo         Please run uninstall-service.bat as Administrator.
    exit /b 1
)

sc query "%SERVICE_NAME%" >nul 2>&1
if errorlevel 1 (
    echo [INFO] Windows Service "%SERVICE_NAME%" is not registered.
) else (
    sc query "%SERVICE_NAME%" | find /i "STOPPED" >nul
    if errorlevel 1 (
        echo Stopping Windows Service "%SERVICE_NAME%"...
        net stop "%SERVICE_NAME%" >nul 2>&1
    )
    echo Removing Windows Service "%SERVICE_NAME%"...
    sc delete "%SERVICE_NAME%"
    if errorlevel 1 (
        echo [ERROR] Failed to delete Windows Service "%SERVICE_NAME%".
        exit /b 1
    )
    echo [OK] Windows Service "%SERVICE_NAME%" uninstalled.
)

if exist "server.conf" (
    powershell -NoProfile -Command "$p = 'server.conf'; $txt = [System.IO.File]::ReadAllText($p, [System.Text.Encoding]::UTF8); if ($txt -match '(?m)^USE_OS_SERVICE=.*$') { $txt = [regex]::Replace($txt, '(?m)^USE_OS_SERVICE=.*$', 'USE_OS_SERVICE=false') } else { $txt += \"`nUSE_OS_SERVICE=false`n\" }; [System.IO.File]::WriteAllText($p, $txt, (New-Object System.Text.UTF8Encoding($false)))"
    echo [OK] Updated server.conf ^(USE_OS_SERVICE=false^).
)
exit /b 0
