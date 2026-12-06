# ezScrum v1.8.0 Web Service 部署指南

## 系統需求
- **JDK 8**（需完整 JDK，含 `lib/tools.jar` 供 Jetty Jasper 編譯 JSP）
- **MySQL 8**（或 MySQL 5.7+）

## 目錄結構
- `start.jar`：Jetty 啟動器
- `WebContent/WEB-INF/lib/ezscrum-1.8.0.jar`：ezScrum 主程式 JAR（不含散落 `.class`）
- `setup.bat` / `setup.sh`：首次部署與環境設定腳本（支援互動式與自動化整合）
- `start.bat` / `start.sh`：啟動 Web Service（支援 `--foreground` 供 systemd / Docker 使用）
- `stop.bat` / `stop.sh`：停止 Web Service

---

## 1. 互動式部署（一般使用者）

解壓縮後，**第一步先執行部署設定腳本**：

- **Windows**：
  ```cmd
  setup.bat
  start.bat
  ```
- **Linux / macOS**：
  ```bash
  chmod +x setup.sh start.sh stop.sh
  ./setup.sh
  ./start.sh
  ```

腳本會依序引導輸入 Web Bind Host、Web Port、MySQL Host/Port/DB Name/帳號/密碼與 JDK 8 路徑，並寫入 `ezScrum.ini` 與 `server.conf`（再次執行會自動帶入現有設定作為預設值）。

---

## 2. 自動化整合（CI/CD、Ansible、Docker、無互動腳本）

`setup` 腳本支援 **CLI 參數**、**環境變數** 與 **`--env-file`** 三種無互動輸入方式，優先順序為：`CLI 參數 > 環境變數 > --env-file > 既有設定 > 預設值`。

### 方式 A：CLI 參數（加上 `--non-interactive` 與可選 `--start`）

- **Windows**：
  ```cmd
  setup.bat --non-interactive --host 0.0.0.0 --port 8080 ^
    --db-host 127.0.0.1 --db-port 3306 --db-name ezscrum ^
    --db-user root --db-password "YOUR_PASS" ^
    --java-home "C:\java\jdk8u422-b05" --start
  ```
- **Linux**：
  ```bash
  ./setup.sh --non-interactive --host 0.0.0.0 --port 8080 \
    --db-host 127.0.0.1 --db-port 3306 --db-name ezscrum \
    --db-user root --db-password "YOUR_PASS" \
    --java-home "/usr/lib/jvm/java-8-openjdk-amd64" --start
  ```

### 方式 B：環境變數或 `--env-file`

建立 `deploy.env`：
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

執行：
```bash
./setup.sh --non-interactive --env-file deploy.env --start
```

### 前景啟動（適用 systemd / Docker）
```bash
./start.sh --foreground
```
