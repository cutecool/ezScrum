@echo off
setlocal
cd /d "%~dp0"

set "JAVA_EXE="
if defined EZSCRUM_JAVA_HOME (
    if exist "%EZSCRUM_JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%EZSCRUM_JAVA_HOME%\bin\java.exe"
)
if not defined JAVA_EXE (
    for /d %%D in ("C:\java\jdk-25*") do (
        if exist "%%~fD\bin\java.exe" set "JAVA_EXE=%%~fD\bin\java.exe"
    )
)
if not defined JAVA_EXE (
    if defined JAVA_HOME (
        if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
    )
)
if not defined JAVA_EXE set "JAVA_EXE=java"

echo Starting ezScrum Backend v${project.version} using %JAVA_EXE% ...
if not exist logs mkdir logs
powershell -NoProfile -Command "$p = Start-Process -FilePath '%JAVA_EXE%' -ArgumentList '-cp','libs/*','com.ezscrum.EzScrumApplication' -WorkingDirectory '%CD%' -WindowStyle Hidden -PassThru; Set-Content -Path 'ezscrum-backend.pid' -Value $p.Id -NoNewline; Write-Host ('Started PID: ' + $p.Id)"
echo Swagger UI: http://localhost:8081/swagger-ui.html
echo Health:     http://localhost:8081/actuator/health
echo MCP:        http://localhost:8081/api/mcp
endlocal