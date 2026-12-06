#!/usr/bin/env bash
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
INI_PATH="$APP_DIR/ezScrum.ini"
CONF_PATH="$APP_DIR/server.conf"

show_usage() {
  cat <<'EOF'
ezScrum v1.8.0 Setup & Configuration Script (Linux / macOS)

Usage:
  ./setup.sh [options]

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
EOF
}

CLI_HOST=""
CLI_PORT=""
CLI_DB_HOST=""
CLI_DB_PORT=""
CLI_DB_NAME=""
CLI_DB_USER=""
CLI_DB_PASS=""
CLI_DB_PASS_SET=0
CLI_JAVA_HOME=""
CLI_JVM_OPTS=""
NON_INTERACTIVE=0
AUTO_START=0
ENV_FILE="${EZSCRUM_ENV_FILE:-}"

while [[ $# -gt 0 ]]; do
  case "$1" in
    -h|--help) show_usage; exit 0 ;;
    -y|--non-interactive) NON_INTERACTIVE=1; shift ;;
    --start) AUTO_START=1; shift ;;
    --host) CLI_HOST="$2"; shift 2 ;;
    --port) CLI_PORT="$2"; shift 2 ;;
    --db-host) CLI_DB_HOST="$2"; shift 2 ;;
    --db-port) CLI_DB_PORT="$2"; shift 2 ;;
    --db-name) CLI_DB_NAME="$2"; shift 2 ;;
    --db-user) CLI_DB_USER="$2"; shift 2 ;;
    --db-password) CLI_DB_PASS="$2"; CLI_DB_PASS_SET=1; shift 2 ;;
    --java-home) CLI_JAVA_HOME="$2"; shift 2 ;;
    --jvm-opts) CLI_JVM_OPTS="$2"; shift 2 ;;
    --env-file) ENV_FILE="$2"; shift 2 ;;
    *) echo "ERROR: Unknown argument: $1 (use --help for usage)" >&2; exit 1 ;;
  esac
done

case "${EZSCRUM_NON_INTERACTIVE:-}" in 1|true|TRUE|yes|YES) NON_INTERACTIVE=1 ;; esac
case "${EZSCRUM_AUTO_START:-}" in 1|true|TRUE|yes|YES) AUTO_START=1 ;; esac

# Load optional --env-file without overwriting already exported env vars
if [[ -n "$ENV_FILE" ]]; then
  if [[ ! -f "$ENV_FILE" ]]; then
    echo "ERROR: Env file not found: $ENV_FILE" >&2
    exit 1
  fi
  while IFS= read -r line || [[ -n "$line" ]]; do
    line="${line%$'\r'}"
    [[ -z "$line" || "$line" =~ ^[[:space:]]*# ]] && continue
    if [[ "$line" == *=* ]]; then
      k="${line%%=*}"
      v="${line#*=}"
      k="$(echo "$k" | xargs)"
      v="$(echo "$v" | sed -e 's/^[[:space:]]*//' -e 's/[[:space:]]*$//' -e 's/^"//' -e 's/"$//' -e "s/^'//" -e "s/'$//")"
      if [[ -z "${!k+x}" ]]; then
        export "$k=$v"
      fi
    fi
  done < "$ENV_FILE"
fi

read_prop() {
  local file="$1" key="$2"
  [[ -f "$file" ]] || return 0
  awk -F'=' -v k="$key" '
    $0 !~ /^[[:space:]]*#/ && index($0, "=") > 0 {
      name=$1; gsub(/^[[:space:]]+|[[:space:]]+$/, "", name);
      if (name == k) {
        val=substr($0, index($0, "=") + 1);
        gsub(/\r$/, "", val);
        gsub(/^[[:space:]]+|[[:space:]]+$/, "", val);
        print val;
        exit;
      }
    }' "$file"
}

EX_HOST="$(read_prop "$CONF_PATH" "JETTY_HOST")"
EX_PORT="$(read_prop "$CONF_PATH" "JETTY_PORT")"
EX_JAVA_HOME="$(read_prop "$CONF_PATH" "JAVA_HOME")"
EX_JVM_OPTS="$(read_prop "$CONF_PATH" "JVM_OPTS")"

EX_SERVER_URL="$(read_prop "$INI_PATH" "ServerUrl")"
[[ "$EX_SERVER_URL" == "YOUR_IP_ADDRESS" ]] && EX_SERVER_URL=""
EX_DB_HOST=""
EX_DB_PORT=""
if [[ -n "$EX_SERVER_URL" ]]; then
  if [[ "$EX_SERVER_URL" == *:* ]]; then
    EX_DB_HOST="${EX_SERVER_URL%:*}"
    EX_DB_PORT="${EX_SERVER_URL##*:}"
  else
    EX_DB_HOST="$EX_SERVER_URL"
    EX_DB_PORT="3306"
  fi
fi
EX_DB_NAME="$(read_prop "$INI_PATH" "DatabaseName")"
[[ "$EX_DB_NAME" == "YOUR_DB_NAME" ]] && EX_DB_NAME=""
EX_DB_USER="$(read_prop "$INI_PATH" "Account")"
[[ "$EX_DB_USER" == "YOUR_ACCOUNT_NAME" ]] && EX_DB_USER=""
EX_DB_PASS="$(read_prop "$INI_PATH" "Password")"
[[ "$EX_DB_PASS" == "YOUR_PASSWORD" ]] && EX_DB_PASS=""

detect_jdk8() {
  if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/java" ]]; then
    echo "$JAVA_HOME"
    return
  fi
  if command -v java >/dev/null 2>&1; then
    local jbin
    jbin="$(readlink -f "$(command -v java)" 2>/dev/null || command -v java)"
    echo "$(dirname "$(dirname "$jbin")")"
  fi
}

DEF_HOST="${CLI_HOST:-${EZSCRUM_HOST:-${EX_HOST:-0.0.0.0}}}"
DEF_PORT="${CLI_PORT:-${EZSCRUM_PORT:-${EX_PORT:-8080}}}"
DEF_DB_HOST="${CLI_DB_HOST:-${EZSCRUM_DB_HOST:-${EX_DB_HOST:-127.0.0.1}}}"
DEF_DB_PORT="${CLI_DB_PORT:-${EZSCRUM_DB_PORT:-${EX_DB_PORT:-3306}}}"
DEF_DB_NAME="${CLI_DB_NAME:-${EZSCRUM_DB_NAME:-${EX_DB_NAME:-ezscrum}}}"
DEF_DB_USER="${CLI_DB_USER:-${EZSCRUM_DB_USER:-${EX_DB_USER:-root}}}"
if [[ "$CLI_DB_PASS_SET" -eq 1 ]]; then
  DEF_DB_PASS="$CLI_DB_PASS"
elif [[ -n "${EZSCRUM_DB_PASSWORD+x}" ]]; then
  DEF_DB_PASS="$EZSCRUM_DB_PASSWORD"
else
  DEF_DB_PASS="$EX_DB_PASS"
fi
DETECTED_JAVA="$(detect_jdk8)"
DEF_JAVA_HOME="${CLI_JAVA_HOME:-${EZSCRUM_JAVA_HOME:-${EX_JAVA_HOME:-$DETECTED_JAVA}}}"
DEF_JVM_OPTS="${CLI_JVM_OPTS:-${EZSCRUM_JVM_OPTS:-${EX_JVM_OPTS:--Xms256m -Xmx1024m}}}"

if [[ "$NON_INTERACTIVE" -eq 1 ]]; then
  WEB_HOST="$DEF_HOST"
  WEB_PORT="$DEF_PORT"
  DB_HOST="$DEF_DB_HOST"
  DB_PORT="$DEF_DB_PORT"
  DB_NAME="$DEF_DB_NAME"
  DB_USER="$DEF_DB_USER"
  DB_PASS="$DEF_DB_PASS"
  JAVA_HOME_VAL="$DEF_JAVA_HOME"
  JVM_OPTS_VAL="$DEF_JVM_OPTS"
else
  echo ""
  echo "=============================================="
  echo "  ezScrum v1.8.0 Web Service Setup"
  echo "=============================================="
  echo "Press Enter to accept the default value in [brackets]."
  echo ""

  read -r -p "Web Bind Host (0.0.0.0 for all interfaces) [$DEF_HOST]: " WEB_HOST
  WEB_HOST="${WEB_HOST:-$DEF_HOST}"

  read -r -p "Web Port [$DEF_PORT]: " WEB_PORT
  WEB_PORT="${WEB_PORT:-$DEF_PORT}"

  read -r -p "MySQL Host [$DEF_DB_HOST]: " DB_HOST
  DB_HOST="${DB_HOST:-$DEF_DB_HOST}"

  read -r -p "MySQL Port [$DEF_DB_PORT]: " DB_PORT
  DB_PORT="${DB_PORT:-$DEF_DB_PORT}"

  read -r -p "MySQL Database Name [$DEF_DB_NAME]: " DB_NAME
  DB_NAME="${DB_NAME:-$DEF_DB_NAME}"

  read -r -p "MySQL Username [$DEF_DB_USER]: " DB_USER
  DB_USER="${DB_USER:-$DEF_DB_USER}"

  PASS_HINT="(empty)"
  [[ -n "$DEF_DB_PASS" ]] && PASS_HINT="(keep existing)"
  read -r -s -p "MySQL Password [$PASS_HINT]: " ENTERED_PASS
  echo ""
  DB_PASS="${ENTERED_PASS:-$DEF_DB_PASS}"

  read -r -p "JDK 8 Home (containing bin/java & lib/tools.jar) [$DEF_JAVA_HOME]: " JAVA_HOME_VAL
  JAVA_HOME_VAL="${JAVA_HOME_VAL:-$DEF_JAVA_HOME}"

  read -r -p "JVM Options [$DEF_JVM_OPTS]: " JVM_OPTS_VAL
  JVM_OPTS_VAL="${JVM_OPTS_VAL:-$DEF_JVM_OPTS}"
fi

# Validate ports
if ! [[ "$WEB_PORT" =~ ^[0-9]+$ ]] || (( WEB_PORT < 1 || WEB_PORT > 65535 )); then
  echo "ERROR: Invalid Web Port: $WEB_PORT (must be 1..65535)" >&2
  exit 1
fi
if ! [[ "$DB_PORT" =~ ^[0-9]+$ ]] || (( DB_PORT < 1 || DB_PORT > 65535 )); then
  echo "ERROR: Invalid MySQL Port: $DB_PORT (must be 1..65535)" >&2
  exit 1
fi

# Validate JDK
if [[ -z "$JAVA_HOME_VAL" || ! -x "$JAVA_HOME_VAL/bin/java" ]]; then
  echo "ERROR: JDK not found at '$JAVA_HOME_VAL'. Specify a valid JDK 8 via --java-home or EZSCRUM_JAVA_HOME." >&2
  exit 1
fi
if [[ ! -f "$JAVA_HOME_VAL/lib/tools.jar" ]]; then
  echo "WARNING: lib/tools.jar not found under '$JAVA_HOME_VAL'. JSP compilation on Jetty requires full JDK 8." >&2
fi

if [[ "$DB_PORT" == "3306" ]]; then
  SERVER_URL="$DB_HOST"
else
  SERVER_URL="${DB_HOST}:${DB_PORT}"
fi

cat > "$INI_PATH" <<EOF
#####################
#  ezScrum ini File
#####################

## Test Mode
Mode = false

## Default

# Server URL
ServerUrl = ${SERVER_URL}

# Service Path
ServicePath = /mantis/mc/mantisconnect.php

# Database Account
Account = ${DB_USER}

# Database Password
Password = ${DB_PASS}

# Database Type
DatabaseType = MySQL

# Database Name
DatabaseName = ${DB_NAME}
EOF

cat > "$CONF_PATH" <<EOF
# ezScrum v1.8.0 Web Service Runtime Configuration
JETTY_HOST=${WEB_HOST}
JETTY_PORT=${WEB_PORT}
JAVA_HOME=${JAVA_HOME_VAL}
JVM_OPTS=${JVM_OPTS_VAL}
EOF

chmod +x "$APP_DIR/start.sh" "$APP_DIR/stop.sh" "$APP_DIR/setup.sh" 2>/dev/null || true

# Optional quick TCP check
if command -v timeout >/dev/null 2>&1; then
  if timeout 2 bash -c "cat < /dev/null > /dev/tcp/${DB_HOST}/${DB_PORT}" 2>/dev/null; then
    echo "[OK] MySQL port reachable at ${DB_HOST}:${DB_PORT}"
  else
    echo "[WARN] Could not reach MySQL at ${DB_HOST}:${DB_PORT} (verify MySQL is running before starting ezScrum)."
  fi
fi

echo ""
echo "[OK] Configuration written successfully:"
echo "     - $INI_PATH (DB: ${SERVER_URL}/${DB_NAME}, User: ${DB_USER})"
echo "     - $CONF_PATH (Web: http://${WEB_HOST}:${WEB_PORT}/ezScrum)"
echo ""

if [[ "$AUTO_START" -eq 1 ]]; then
  echo "Starting ezScrum Web Service..."
  exec "$APP_DIR/start.sh"
else
  echo "Next step: run './start.sh' to start ezScrum."
fi
