@echo off
setlocal EnableDelayedExpansion
set "APP_DIR=%~dp0"
cd /d "%APP_DIR%"

if not exist "ezScrum.ini" (
    echo [ERROR] ezScrum.ini not found. Please run setup.bat first.
    exit /b 1
)
if not exist "server.conf" (
    echo [ERROR] server.conf not found. Please run setup.bat first.
    exit /b 1
)

set "JETTY_HOST=0.0.0.0"
set "JETTY_PORT=8080"
set "CFG_JAVA_HOME="
set "JVM_OPTS=-Xms256m -Xmx1024m"
set "USE_OS_SERVICE=false"
set "SERVICE_NAME=ezScrum"

for /f "usebackq tokens=1,* delims==" %%A in ("server.conf") do (
    set "K=%%A"
    if not "!K:~0,1!"=="#" (
        if /i "!K!"=="JETTY_HOST" set "JETTY_HOST=%%B"
        if /i "!K!"=="JETTY_PORT" set "JETTY_PORT=%%B"
        if /i "!K!"=="JAVA_HOME" set "CFG_JAVA_HOME=%%B"
        if /i "!K!"=="JVM_OPTS" set "JVM_OPTS=%%B"
        if /i "!K!"=="USE_OS_SERVICE" set "USE_OS_SERVICE=%%B"
        if /i "!K!"=="SERVICE_NAME" set "SERVICE_NAME=%%B"
    )
)

set "FOREGROUND=0"
set "NO_SERVICE=0"
if /i "%~1"=="--foreground" set "FOREGROUND=1"
if /i "%~1"=="-f" set "FOREGROUND=1"
if /i "%~1"=="--no-service" set "NO_SERVICE=1"

if "%FOREGROUND%"=="0" if "%NO_SERVICE%"=="0" if /i "%USE_OS_SERVICE%"=="true" (
    sc query "%SERVICE_NAME%" >nul 2>&1
    if not errorlevel 1 (
        sc query "%SERVICE_NAME%" | find /i "RUNNING" >nul
        if not errorlevel 1 (
            echo [INFO] ezScrum Windows Service "%SERVICE_NAME%" is already running.
            echo        URL : http://%JETTY_HOST%:%JETTY_PORT%/ezScrum
            exit /b 0
        )
        echo Starting ezScrum via Windows Service "%SERVICE_NAME%"...
        net start "%SERVICE_NAME%"
        if errorlevel 1 (
            echo [ERROR] Failed to start Windows Service "%SERVICE_NAME%".
            echo         Please run start.bat as Administrator, or check logs\service-stderr.log.
            echo         (To launch directly without OS service, run: start.bat --no-service or start.bat --foreground)
            exit /b 1
        )
        echo [OK] ezScrum Windows Service "%SERVICE_NAME%" started.
        echo      URL : http://%JETTY_HOST%:%JETTY_PORT%/ezScrum
        echo      Logs: logs\service-stderr.log
        exit /b 0
    ) else (
        echo [WARN] Configured Windows Service "%SERVICE_NAME%" is not registered. Falling back to background process.
        echo        Run setup.bat as Administrator to re-register the Windows Service.
    )
)

if not "%CFG_JAVA_HOME%"=="" set "JAVA_HOME=%CFG_JAVA_HOME%"
set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if not exist "%JAVA_EXE%" (
    echo [ERROR] java.exe not found at "%JAVA_EXE%". Please re-run setup.bat with a valid JDK 8 path.
    exit /b 1
)

set "CP=start.jar;lib\*;lib\Jetty\*;lib\tomcat5.5\*;WebContent\WEB-INF\lib\ant.jar;WebContent\WEB-INF\lib\ant-launcher.jar"
if exist "%JAVA_HOME%\lib\tools.jar" set "CP=%CP%;%JAVA_HOME%\lib\tools.jar"

if not exist "logs" mkdir "logs"

if "%FOREGROUND%"=="1" (
    echo Starting ezScrum v1.8.0 in foreground on http://%JETTY_HOST%:%JETTY_PORT%/ezScrum ...
    "%JAVA_EXE%" %JVM_OPTS% -Djetty.host=%JETTY_HOST% -Djetty.port=%JETTY_PORT% -cp "%CP%" ntut.csie.ezScrum.web.JettyServer
    exit /b %ERRORLEVEL%
)

if exist "ezscrum.pid" (
    set /p OLD_PID=<"ezscrum.pid"
    tasklist /FI "PID eq !OLD_PID!" 2>nul | find /i "!OLD_PID!" >nul
    if not errorlevel 1 (
        echo [WARN] ezScrum appears to be already running ^(PID !OLD_PID!^). Run stop.bat first.
        exit /b 1
    )
    del /f /q "ezscrum.pid" >nul 2>&1
)

echo Starting ezScrum v1.8.0 in background on http://%JETTY_HOST%:%JETTY_PORT%/ezScrum ...
set "EZ_WORK_DIR=%CD%"
powershell -NoProfile -Command "$cpArg = [char]34 + $env:CP + [char]34; $argList = @($env:JVM_OPTS.Split(' ', [System.StringSplitOptions]::RemoveEmptyEntries)) + @('-Djetty.host=' + $env:JETTY_HOST, '-Djetty.port=' + $env:JETTY_PORT, '-cp', $cpArg, 'ntut.csie.ezScrum.web.JettyServer'); $p = Start-Process -FilePath $env:JAVA_EXE -ArgumentList $argList -WorkingDirectory $env:EZ_WORK_DIR -RedirectStandardOutput 'logs\jetty-stdout.log' -RedirectStandardError 'logs\jetty-stderr.log' -WindowStyle Hidden -PassThru; [System.IO.File]::WriteAllText('ezscrum.pid', [string]$p.Id); Write-Host ('[OK] ezScrum started (PID ' + $p.Id + '). Logs: logs\jetty-stderr.log')"
exit /b %ERRORLEVEL%
