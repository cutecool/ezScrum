@echo off
setlocal EnableDelayedExpansion
set "APP_DIR=%~dp0"
cd /d "%APP_DIR%"

set "JETTY_HOST=0.0.0.0"
set "JETTY_PORT=8080"
set "USE_OS_SERVICE=false"
set "SERVICE_NAME=ezScrum"

if exist "server.conf" (
    for /f "usebackq tokens=1,* delims==" %%A in ("server.conf") do (
        set "K=%%A"
        if not "!K:~0,1!"=="#" (
            if /i "!K!"=="JETTY_HOST" set "JETTY_HOST=%%B"
            if /i "!K!"=="JETTY_PORT" set "JETTY_PORT=%%B"
            if /i "!K!"=="USE_OS_SERVICE" set "USE_OS_SERVICE=%%B"
            if /i "!K!"=="SERVICE_NAME" set "SERVICE_NAME=%%B"
        )
    )
)

echo ==============================================
echo   ezScrum v1.8.0 Service Status
echo ==============================================
echo Install Dir    : %APP_DIR%
echo Configured URL : http://%JETTY_HOST%:%JETTY_PORT%/ezScrum
echo OS Service Mode: %USE_OS_SERVICE% (Name: %SERVICE_NAME%)

sc query "%SERVICE_NAME%" >nul 2>&1
if not errorlevel 1 (
    powershell -NoProfile -Command "$s = Get-Service -Name $env:SERVICE_NAME -ErrorAction SilentlyContinue; $w = Get-CimInstance Win32_Service -Filter ('Name=' + [char]39 + $env:SERVICE_NAME + [char]39) -ErrorAction SilentlyContinue; if ($s) { Write-Host ('Service State  : ' + $s.Status) }; if ($w) { Write-Host ('Startup Type   : ' + $w.StartMode + ' (DelayedAutoStart=' + $w.DelayedAutoStart + ')'); Write-Host ('Wrapper PID    : ' + $w.ProcessId) }"
) else (
    echo Service State  : Not registered
)

if exist "ezscrum.pid" (
    set /p JAVA_PID=<"ezscrum.pid"
    tasklist /FI "PID eq !JAVA_PID!" 2>nul | find /i "!JAVA_PID!" >nul
    if not errorlevel 1 (
        echo Java Process   : RUNNING ^(PID !JAVA_PID!^)
    ) else (
        echo Java Process   : NOT RUNNING ^(stale ezscrum.pid: !JAVA_PID!^)
    )
) else (
    echo Java Process   : No PID file
)
echo Logs Dir       : %APP_DIR%logs
exit /b 0
