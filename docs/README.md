![logo](https://raw.githubusercontent.com/ezScrum/ezScrum/master/WebContent/images/readme/ezscrum_log_big.png) ezScrum
=======

ezScrum is a web-based agile project management tool for Scrum.

- Easy to use
- Easy to manage
- Web based
- Open source

## Version
**v1.9.0** — See [RELEASE_NOTES.md](RELEASE_NOTES.md) for full release details.

## License
GPL v2

## Snapshot
![Snapshot](https://raw.githubusercontent.com/ezScrum/ezScrum/master/WebContent/images/readme/snapshot.png)

---

## System Requirements
- **JDK 8** (full JDK required, including `lib/tools.jar` for Jetty Jasper JSP compilation)
- **MySQL 8.0** (or MySQL 5.7+)

---

## Quick Start (Standalone Release Package)

Download and extract the release archive for your OS:
- **Windows**: `ezScrum-1.9.0.zip`
- **Linux / macOS**: `ezScrum-1.9.0.tar.gz`

### 1. Interactive Setup, OS Service & Start

- **Windows** (run as **Administrator** to register Windows Service for boot auto-start):
  ```cmd
  setup.bat
  start.bat
  status.bat
  ```
  To stop or remove the service:
  ```cmd
  stop.bat
  uninstall-service.bat
  ```

- **Linux / macOS** (use `sudo` on Linux to register the `systemd` service for boot auto-start):
  ```bash
  chmod +x setup.sh start.sh stop.sh status.sh uninstall-service.sh
  sudo ./setup.sh
  ./start.sh
  ./status.sh
  ```
  To stop or remove the service:
  ```bash
  ./stop.sh
  ./uninstall-service.sh
  ```

The `setup` script prompts for Web Host/Port, MySQL Host/Port/Database/Account/Password, JDK 8 path, and OS Service registration, then generates `ezScrum.ini` and `server.conf`.

### 2. Non-Interactive / Automated Deployment

Both `setup.bat` and `setup.sh` support CLI flags, environment variables, and `--env-file` for CI/CD, Ansible, or Docker automation (see [DEPLOY.md](DEPLOY.md) for all options):

- **Windows**:
  ```cmd
  setup.bat --non-interactive --host 0.0.0.0 --port 8080 ^
    --db-host 127.0.0.1 --db-port 3306 --db-name ezscrum ^
    --db-user root --db-password "YOUR_PASSWORD" ^
    --java-home "C:\java\jdk8u422-b05" --start
  ```

- **Linux / macOS**:
  ```bash
  ./setup.sh --non-interactive --host 0.0.0.0 --port 8080 \
    --db-host 127.0.0.1 --db-port 3306 --db-name ezscrum \
    --db-user root --db-password "YOUR_PASSWORD" \
    --java-home "/usr/lib/jvm/java-8-openjdk-amd64" --start
  ```

- For foreground execution (e.g., `systemd` / Docker):
  ```bash
  ./start.sh --foreground
  ```

### 3. Access ezScrum
Open a browser and visit:
```
http://<HOST>:<PORT>/ezScrum/
```
(Default: `http://localhost:8080/ezScrum/`)

---

## Configuration Notes
- Database connection settings are stored in `ezScrum.ini` (`ServerUrl` supports both `host` and `host:port` format).
- Web server bind address, port, `JAVA_HOME`, and `JVM_OPTS` are stored in `server.conf`.
- Displayed system version and copyright year are configured in `WebContent/configurations/SystemVersion.properties` (`System_Version` and `System_Copyright_Year`).

## Upgrading from ezScrum v1.7.x / v1.8.0
- **From v1.8.0**: `v1.9.0` uses the exact same MySQL 8 database schema as `v1.8.0`. Simply deploy the `v1.9.0` archive and point `ezScrum.ini` to your existing `v1.8.0` database — no database migration is required.
- **From v1.7.x**: To migrate legacy v1.7.x Mantis DB + XML workspace data (including multi-project workspaces, histories, attachments, and roles), run the companion **ezScrumMigrationTool** portable package (`ezscrum-migration-tool-windows.zip` / `ezscrum-migration-tool-linux.tar.gz`) before starting ezScrum v1.9.0.

## Building Release Packages from Source
With JDK 8 installed, use the included Maven Wrapper (`mvnw` / `mvnw.cmd`) with the `release` profile (no global Maven or Ant installation required):
- **Windows**:
  ```cmd
  mvnw.cmd clean package -Prelease -DskipTests
  ```
- **Linux / macOS**:
  ```bash
  ./mvnw clean package -Prelease -DskipTests
  ```
This compiles `java/` into `WebContent/WEB-INF/lib/ezscrum-1.9.0.jar` (with zero loose `.class` files) and generates slimmed OS-specific archives in `dist/`:
- `dist/ezScrum-1.9.0.zip` (Windows scripts and native `ezScrumService.exe` wrapper only)
- `dist/ezScrum-1.9.0.tar.gz` (Linux/macOS shell scripts only, with LF line endings and `755` permissions)
