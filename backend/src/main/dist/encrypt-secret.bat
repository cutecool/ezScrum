@echo off
setlocal
cd /d "%~dp0"
if "%~1"=="" (
    echo Usage: encrypt-secret.bat ^<plaintext-secret^>
    exit /b 1
)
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
"%JAVA_EXE%" -cp "libs/*" com.ezscrum.EzScrumApplication --encrypt-secret "%~1"
endlocal