<#
.SYNOPSIS
    ezScrum v1.8.0 Deployment Configuration Script (Windows)
.DESCRIPTION
    Configures ezScrum.ini and server.conf for standalone Jetty Web Service deployment.
    Supports interactive prompts as well as non-interactive automation via CLI flags,
    environment variables, or an --env-file.
.EXAMPLE
    .\setup.ps1
    .\setup.bat --non-interactive --port 8080 --db-host 127.0.0.1 --db-port 3306 --db-name ezscrum --db-user root --db-password secret
    .\setup.bat --non-interactive --env-file deploy.env --start
#>

$ErrorActionPreference = "Stop"
$AppDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$IniPath = Join-Path $AppDir "ezScrum.ini"
$ConfPath = Join-Path $AppDir "server.conf"

function Show-Usage {
    Write-Host @"
ezScrum v1.8.0 Setup & Configuration Script

Usage:
  setup.bat [options]

Options:
  --host <addr>           Web bind host (default: 0.0.0.0, env: EZSCRUM_HOST)
  --port <port>           Web listen port (default: 8080, env: EZSCRUM_PORT)
  --db-host <host>        MySQL host or IP (default: 127.0.0.1, env: EZSCRUM_DB_HOST)
  --db-port <port>        MySQL port (default: 3306, env: EZSCRUM_DB_PORT)
  --db-name <name>        MySQL database name (default: ezscrum, env: EZSCRUM_DB_NAME)
  --db-user <user>        MySQL username (default: root, env: EZSCRUM_DB_USER)
  --db-password <pass>    MySQL password (env: EZSCRUM_DB_PASSWORD)
  --java-home <path>      JDK 8 home directory (env: EZSCRUM_JAVA_HOME or JAVA_HOME)
  --jvm-opts <opts>       JVM options (default: -Xms256m -Xmx1024m, env: EZSCRUM_JVM_OPTS)
  --env-file <path>       Load KEY=VALUE defaults from file (env: EZSCRUM_ENV_FILE)
  --non-interactive, -y   Run without prompts (for CI/CD & automation)
  --start                 Automatically start ezScrum after configuration
  --help, -h              Show this help message
"@
}

# Parse Unix-style & PowerShell-style CLI arguments cleanly
$cli = @{}
$nonInteractive = $false
$autoStart = $false
$envFile = $env:EZSCRUM_ENV_FILE

for ($i = 0; $i -lt $args.Count; $i++) {
    $arg = [string]$args[$i]
    switch -Regex ($arg) {
        '^(-h|--help|-\?)$' { Show-Usage; exit 0 }
        '^(-y|--non-interactive|-NonInteractive)$' { $nonInteractive = $true }
        '^(--start|-Start)$' { $autoStart = $true }
        '^(--host|-WebHost)$' { $i++; $cli["host"] = $args[$i] }
        '^(--port|-WebPort)$' { $i++; $cli["port"] = $args[$i] }
        '^(--db-host|-DbHost)$' { $i++; $cli["db_host"] = $args[$i] }
        '^(--db-port|-DbPort)$' { $i++; $cli["db_port"] = $args[$i] }
        '^(--db-name|-DbName)$' { $i++; $cli["db_name"] = $args[$i] }
        '^(--db-user|-DbUser)$' { $i++; $cli["db_user"] = $args[$i] }
        '^(--db-password|-DbPassword)$' { $i++; $cli["db_password"] = $args[$i] }
        '^(--java-home|-JavaHome)$' { $i++; $cli["java_home"] = $args[$i] }
        '^(--jvm-opts|-JvmOpts)$' { $i++; $cli["jvm_opts"] = $args[$i] }
        '^(--env-file|-EnvFile)$' { $i++; $envFile = $args[$i] }
        default {
            Write-Error "Unknown argument: $arg (use --help for usage)"
            exit 1
        }
    }
}

if ($env:EZSCRUM_NON_INTERACTIVE -match '^(1|true|yes)$') { $nonInteractive = $true }
if ($env:EZSCRUM_AUTO_START -match '^(1|true|yes)$') { $autoStart = $true }

function Read-KeyValueFile([string]$Path) {
    $map = @{}
    if (Test-Path $Path) {
        foreach ($line in Get-Content -Path $Path -Encoding UTF8) {
            $trimmed = $line.Trim()
            if (-not $trimmed -or $trimmed.StartsWith("#")) { continue }
            $eq = $trimmed.IndexOf("=")
            if ($eq -gt 0) {
                $k = $trimmed.Substring(0, $eq).Trim()
                $v = $trimmed.Substring($eq + 1).Trim()
                if (($v.StartsWith('"') -and $v.EndsWith('"')) -or ($v.StartsWith("'") -and $v.EndsWith("'"))) {
                    $v = $v.Substring(1, $v.Length - 2)
                }
                $map[$k] = $v
            }
        }
    }
    return $map
}

# Load optional --env-file
$fileEnv = @{}
if ($envFile) {
    if (-not (Test-Path $envFile)) {
        Write-Error "Env file not found: $envFile"
        exit 1
    }
    $fileEnv = Read-KeyValueFile $envFile
}

# Load existing ezScrum.ini and server.conf as fallback defaults
$existingIni = Read-KeyValueFile $IniPath
$existingConf = Read-KeyValueFile $ConfPath

$existingDbHost = ""
$existingDbPort = ""
if ($existingIni.ContainsKey("ServerUrl") -and $existingIni["ServerUrl"] -ne "YOUR_IP_ADDRESS") {
    $su = $existingIni["ServerUrl"]
    if ($su.Contains(":")) {
        $idx = $su.LastIndexOf(":")
        $existingDbHost = $su.Substring(0, $idx)
        $existingDbPort = $su.Substring($idx + 1)
    } else {
        $existingDbHost = $su
        $existingDbPort = "3306"
    }
}

function Resolve-Value([string]$CliKey, [string]$EnvName, [string]$ExistingVal, [string]$DefaultVal) {
    if ($cli.ContainsKey($CliKey) -and $null -ne $cli[$CliKey]) { return [string]$cli[$CliKey] }
    $envVal = [System.Environment]::GetEnvironmentVariable($EnvName)
    if (-not [string]::IsNullOrEmpty($envVal)) { return $envVal }
    if ($fileEnv.ContainsKey($EnvName) -and -not [string]::IsNullOrEmpty($fileEnv[$EnvName])) { return $fileEnv[$EnvName] }
    if (-not [string]::IsNullOrEmpty($ExistingVal)) { return $ExistingVal }
    return $DefaultVal
}

function Detect-Jdk8 {
    $candidates = @()
    if ($env:JAVA_HOME) { $candidates += $env:JAVA_HOME }
    $javaCmd = Get-Command java.exe -ErrorAction SilentlyContinue
    if ($javaCmd) {
        $candidates += (Split-Path (Split-Path $javaCmd.Source -Parent) -Parent)
    }
    if (Test-Path "C:\java") {
        Get-ChildItem "C:\java" -Directory -ErrorAction SilentlyContinue | Where-Object { $_.Name -match "jdk.*8|1\.8" } | ForEach-Object { $candidates += $_.FullName }
    }
    if (Test-Path "C:\Program Files\Java") {
        Get-ChildItem "C:\Program Files\Java" -Directory -ErrorAction SilentlyContinue | Where-Object { $_.Name -match "jdk.*8|1\.8" } | ForEach-Object { $candidates += $_.FullName }
    }
    foreach ($c in ($candidates | Select-Object -Unique)) {
        if ($c -and (Test-Path (Join-Path $c "bin\java.exe")) -and (Test-Path (Join-Path $c "lib\tools.jar"))) {
            return $c
        }
    }
    foreach ($c in ($candidates | Select-Object -Unique)) {
        if ($c -and (Test-Path (Join-Path $c "bin\java.exe"))) {
            return $c
        }
    }
    return ""
}

$defHost = Resolve-Value "host" "EZSCRUM_HOST" $existingConf["JETTY_HOST"] "0.0.0.0"
$defPort = Resolve-Value "port" "EZSCRUM_PORT" $existingConf["JETTY_PORT"] "8080"
$defDbHost = Resolve-Value "db_host" "EZSCRUM_DB_HOST" $existingDbHost "127.0.0.1"
$defDbPort = Resolve-Value "db_port" "EZSCRUM_DB_PORT" $existingDbPort "3306"
$existingDbName = if ($existingIni["DatabaseName"] -and $existingIni["DatabaseName"] -ne "YOUR_DB_NAME") { $existingIni["DatabaseName"] } else { "" }
$existingDbUser = if ($existingIni["Account"] -and $existingIni["Account"] -ne "YOUR_ACCOUNT_NAME") { $existingIni["Account"] } else { "" }
$existingDbPass = if ($existingIni["Password"] -and $existingIni["Password"] -ne "YOUR_PASSWORD") { $existingIni["Password"] } else { "" }
$defDbName = Resolve-Value "db_name" "EZSCRUM_DB_NAME" $existingDbName "ezscrum"
$defDbUser = Resolve-Value "db_user" "EZSCRUM_DB_USER" $existingDbUser "root"
$defDbPass = Resolve-Value "db_password" "EZSCRUM_DB_PASSWORD" $existingDbPass ""
$detectedJava = Detect-Jdk8
$defJavaHome = Resolve-Value "java_home" "EZSCRUM_JAVA_HOME" $(if ($existingConf["JAVA_HOME"]) { $existingConf["JAVA_HOME"] } else { $detectedJava }) ""
$defJvmOpts = Resolve-Value "jvm_opts" "EZSCRUM_JVM_OPTS" $existingConf["JVM_OPTS"] "-Xms256m -Xmx1024m"

if ($nonInteractive) {
    $webHost = $defHost
    $webPort = $defPort
    $dbHost = $defDbHost
    $dbPort = $defDbPort
    $dbName = $defDbName
    $dbUser = $defDbUser
    $dbPass = $defDbPass
    $javaHome = $defJavaHome
    $jvmOpts = $defJvmOpts
} else {
    Write-Host ""
    Write-Host "==============================================" -ForegroundColor Cyan
    Write-Host "  ezScrum v1.8.0 Web Service Setup" -ForegroundColor Cyan
    Write-Host "==============================================" -ForegroundColor Cyan
    Write-Host "Press Enter to accept the default value in [brackets]."
    Write-Host ""

    function Prompt-Val([string]$Label, [string]$Default) {
        $inputVal = Read-Host "$Label [$Default]"
        if ([string]::IsNullOrWhiteSpace($inputVal)) { return $Default }
        return $inputVal.Trim()
    }

    $webHost = Prompt-Val "Web Bind Host (0.0.0.0 for all interfaces)" $defHost
    $webPort = Prompt-Val "Web Port" $defPort
    $dbHost = Prompt-Val "MySQL Host" $defDbHost
    $dbPort = Prompt-Val "MySQL Port" $defDbPort
    $dbName = Prompt-Val "MySQL Database Name" $defDbName
    $dbUser = Prompt-Val "MySQL Username" $defDbUser

    $passHint = if ($defDbPass) { "(keep existing)" } else { "(empty)" }
    $secPass = Read-Host "MySQL Password [$passHint]" -AsSecureString
    $bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($secPass)
    try { $enteredPass = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr) } finally { [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr) }
    $dbPass = if ([string]::IsNullOrEmpty($enteredPass)) { $defDbPass } else { $enteredPass }

    $javaHome = Prompt-Val "JDK 8 Home (directory containing bin\java.exe & lib\tools.jar)" $defJavaHome
    $jvmOpts = Prompt-Val "JVM Options" $defJvmOpts
}

# Validate numeric ports
$portNum = 0
if (-not [int]::TryParse($webPort, [ref]$portNum) -or $portNum -lt 1 -or $portNum -gt 65535) {
    Write-Error "Invalid Web Port: $webPort (must be 1..65535)"
    exit 1
}
$dbPortNum = 0
if (-not [int]::TryParse($dbPort, [ref]$dbPortNum) -or $dbPortNum -lt 1 -or $dbPortNum -gt 65535) {
    Write-Error "Invalid MySQL Port: $dbPort (must be 1..65535)"
    exit 1
}

# Validate JDK 8
if (-not $javaHome -or -not (Test-Path (Join-Path $javaHome "bin\java.exe"))) {
    Write-Error "JDK not found at '$javaHome'. Please specify a valid JDK 8 path via --java-home or EZSCRUM_JAVA_HOME."
    exit 1
}
if (-not (Test-Path (Join-Path $javaHome "lib\tools.jar"))) {
    Write-Warning "lib\tools.jar not found under '$javaHome'. JSP compilation on Jetty requires a full JDK 8 (not JRE-only)."
}

# Compose ServerUrl (omit :3306 for default port to match legacy convention)
$serverUrl = if ($dbPort -eq "3306") { $dbHost } else { "${dbHost}:${dbPort}" }

$utf8NoBom = New-Object System.Text.UTF8Encoding($false)

# Write ezScrum.ini
$iniContent = @"
#####################
#  ezScrum ini File
#####################

## Test Mode
Mode = false

## Default

# Server URL
ServerUrl = $serverUrl

# Service Path
ServicePath = /mantis/mc/mantisconnect.php

# Database Account
Account = $dbUser

# Database Password
Password = $dbPass

# Database Type
DatabaseType = MySQL

# Database Name
DatabaseName = $dbName
"@
[System.IO.File]::WriteAllText($IniPath, $iniContent, $utf8NoBom)

# Write server.conf
$confContent = @"
# ezScrum v1.8.0 Web Service Runtime Configuration
JETTY_HOST=$webHost
JETTY_PORT=$webPort
JAVA_HOME=$javaHome
JVM_OPTS=$jvmOpts
"@
[System.IO.File]::WriteAllText($ConfPath, $confContent, $utf8NoBom)

# Optional quick TCP check for MySQL connectivity
try {
    $tcp = New-Object System.Net.Sockets.TcpClient
    $ar = $tcp.BeginConnect($dbHost, $dbPortNum, $null, $null)
    $connected = $ar.AsyncWaitHandle.WaitOne(2000, $false)
    if ($connected -and $tcp.Connected) {
        $tcp.EndConnect($ar)
        Write-Host "[OK] MySQL port reachable at ${dbHost}:${dbPort}" -ForegroundColor Green
    } else {
        Write-Warning "Could not reach MySQL at ${dbHost}:${dbPort} (verify MySQL is running before starting ezScrum)."
    }
    $tcp.Close()
} catch {
    Write-Warning "Could not reach MySQL at ${dbHost}:${dbPort}: $($_.Exception.Message)"
}

Write-Host ""
Write-Host "[OK] Configuration written successfully:" -ForegroundColor Green
Write-Host "     - $IniPath (DB: ${serverUrl}/${dbName}, User: ${dbUser})"
Write-Host "     - $ConfPath (Web: http://${webHost}:${webPort}/ezScrum)"
Write-Host ""

if ($autoStart) {
    Write-Host "Starting ezScrum Web Service..."
    & (Join-Path $AppDir "start.bat")
    exit $LASTEXITCODE
} else {
    Write-Host "Next step: run 'start.bat' to start ezScrum."
}
