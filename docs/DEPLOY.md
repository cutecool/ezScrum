# ezScrum v1.8.0 Web Service Deployment Guide

## System Requirements
- **JDK 8** (full JDK required, including `lib/tools.jar` for Jetty Jasper JSP compilation)
- **MySQL 8** (or MySQL 5.7+)

## Directory Layout
- `start.jar`: Jetty launcher
- `WebContent/WEB-INF/lib/ezscrum-1.8.0.jar`: ezScrum application JAR (no loose `.class` files under `WEB-INF/classes/`)
- `setup.bat` / `setup.sh`: Initial deployment and configuration script (supports both interactive and automated setups)
- `start.bat` / `start.sh`: Starts the web service (supports `--foreground` for `systemd` / Docker)
- `stop.bat` / `stop.sh`: Stops the web service
- `docs/`: Documentation (`README.md`, `RELEASE_NOTES.md`, `DEPLOY.md`)

---

## 1. Interactive Deployment (Standard Setup)

After extracting the release archive, **run the setup script first**:

- **Windows**:
  ```cmd
  setup.bat
  start.bat
  ```
- **Linux / macOS**:
  ```bash
  chmod +x setup.sh start.sh stop.sh
  ./setup.sh
  ./start.sh
  ```

The script prompts for Web Bind Host, Web Port, MySQL Host/Port/Database Name/Account/Password, and JDK 8 path, then writes `ezScrum.ini` and `server.conf` (re-running automatically loads existing values as defaults).

---

## 2. Automated Deployment (CI/CD, Ansible, Docker, Non-Interactive Scripts)

The `setup` script supports three non-interactive input methods — **CLI flags**, **environment variables**, and **`--env-file`** — with the following precedence order: `CLI flags > Environment variables > --env-file > Existing config > Defaults`.

### Option A: CLI Flags (with `--non-interactive` and optional `--start`)

- **Windows**:
  ```cmd
  setup.bat --non-interactive --host 0.0.0.0 --port 8080 ^
    --db-host 127.0.0.1 --db-port 3306 --db-name ezscrum ^
    --db-user root --db-password "YOUR_PASS" ^
    --java-home "C:\java\jdk8u422-b05" --start
  ```
- **Linux / macOS**:
  ```bash
  ./setup.sh --non-interactive --host 0.0.0.0 --port 8080 \
    --db-host 127.0.0.1 --db-port 3306 --db-name ezscrum \
    --db-user root --db-password "YOUR_PASS" \
    --java-home "/usr/lib/jvm/java-8-openjdk-amd64" --start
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
```

Run:
```bash
./setup.sh --non-interactive --env-file deploy.env --start
```

### Foreground Execution (for `systemd` / Docker)
```bash
./start.sh --foreground
```
