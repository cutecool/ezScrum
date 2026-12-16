# ezScrum v1.9.0 Web Service Deployment Guide

## System Requirements
- **JDK 8** (full JDK required, including `lib/tools.jar` for Jetty Jasper JSP compilation)
- **MySQL 8** (or MySQL 5.7+)

## Directory Layout
- `start.jar`: Jetty launcher
- `WebContent/WEB-INF/lib/ezscrum-1.9.0.jar`: ezScrum application JAR (no loose `.class` files under `WEB-INF/classes/`)
- `setup.bat` / `setup.sh`: Initial deployment, configuration, and OS service registration script (supports both interactive and automated setups)
- `start.bat` / `start.sh`: Starts the web service (delegates to the registered OS service automatically; supports `--foreground` and `--no-service`)
- `stop.bat` / `stop.sh`: Stops the web service (delegates to the registered OS service automatically)
- `status.bat` / `status.sh`: Displays OS service registration state, boot auto-start status, Java PID, URL, and log directory
- `uninstall-service.bat` / `uninstall-service.sh`: Stops and removes the registered OS service and switches back to standalone mode
- `ezScrumService.exe` (Windows archive only): Native lightweight Windows Service wrapper
- `docs/`: Documentation (`README.md`, `RELEASE_NOTES.md`, `DEPLOY.md`)

---

## 1. Interactive Deployment (Standard Setup with OS Service)

After extracting the release archive, **run the setup script first** (run as **Administrator** on Windows or with **`sudo`** on Linux to register the OS service for boot auto-start):

- **Windows** (Run Command Prompt / PowerShell **as Administrator**):
  ```cmd
  setup.bat
  start.bat
  status.bat
  ```
- **Linux** (with `systemd`):
  ```bash
  chmod +x setup.sh start.sh stop.sh status.sh uninstall-service.sh
  sudo ./setup.sh
  ./start.sh
  ./status.sh
  ```

The script prompts for Web Bind Host, Web Port, MySQL Host/Port/Database Name/Account/Password, JDK 8 path, and **OS Service registration** (service name and boot auto-start), then writes `ezScrum.ini` and `server.conf`. When OS Service mode is enabled (`USE_OS_SERVICE=true`):
- **Windows**: Registers a native Windows Service (`ezScrum` by default, startup `delayed-auto` with crash auto-restart) visible in `services.msc`, `Get-Service ezScrum`, and `sc query ezScrum`. `start.bat` / `stop.bat` manage the service via `net start` / `net stop`.
- **Linux**: Installs and enables `/etc/systemd/system/ezscrum.service` (`Restart=on-failure`). `./start.sh` / `./stop.sh` manage the service via `systemctl start` / `systemctl stop`.

To run without registering an OS service, answer `N` during interactive setup or pass `--no-service`.

---

## 2. Automated Deployment (CI/CD, Ansible, Docker, Non-Interactive Scripts)

The `setup` script supports three non-interactive input methods — **CLI flags**, **environment variables**, and **`--env-file`** — with the following precedence order: `CLI flags > Environment variables > --env-file > Existing config > Defaults`.

### Option A: CLI Flags (with `--non-interactive`, OS service options, and optional `--start`)

- **Windows** (as Administrator for `--install-service`, or use `--no-service` without Admin):
  ```cmd
  setup.bat --non-interactive --host 0.0.0.0 --port 8080 ^
    --db-host 127.0.0.1 --db-port 3306 --db-name ezscrum ^
    --db-user root --db-password "YOUR_PASS" ^
    --java-home "C:\java\jdk8u422-b05" ^
    --install-service --service-name ezScrum --service-start-type delayed-auto --start
  ```
- **Linux** (with `sudo` for `--install-service`, or use `--no-service` for standalone / container mode):
  ```bash
  sudo ./setup.sh --non-interactive --host 0.0.0.0 --port 8080 \
    --db-host 127.0.0.1 --db-port 3306 --db-name ezscrum \
    --db-user root --db-password "YOUR_PASS" \
    --java-home "/usr/lib/jvm/java-8-openjdk-amd64" \
    --install-service --service-name ezscrum --service-user ezscrum --start
  ```

### Option B: Environment Variables or `--env-file`

Create `deploy.env`:
```properties
EZSCRUM_HOST=0.0.0.0
EZSCRUM_PORT=8080
EZSCRUM_DB_HOST=127.0.0.1
EZSCRUM_DB_PORT=3306
EZSCRUM_DB_NAME=ezscrum
EZSCRUM_DB_USER=root
EZSCRUM_DB_PASSWORD=YOUR_PASS
EZSCRUM_JAVA_HOME=/usr/lib/jvm/java-8-openjdk-amd64
EZSCRUM_JVM_OPTS=-Xms256m -Xmx1024m
EZSCRUM_INSTALL_SERVICE=true
EZSCRUM_SERVICE_NAME=ezscrum
EZSCRUM_SERVICE_START_TYPE=auto
```

Run:
```bash
sudo ./setup.sh --non-interactive --env-file deploy.env --start
```

### Checking Status, Removing OS Service, and Foreground Execution
- **Check service status**: `status.bat` (Windows) / `./status.sh` (Linux)
- **Uninstall OS service**: `uninstall-service.bat` (Windows, as Admin) / `./uninstall-service.sh` (Linux)
- **Foreground execution** (for `systemd` `ExecStart` / Docker):
  ```bash
  ./start.sh --foreground
  ```
- **Direct background execution bypassing OS service**:
  ```cmd
  start.bat --no-service
  ```
