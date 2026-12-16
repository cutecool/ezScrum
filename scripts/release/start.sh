#!/usr/bin/env bash
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$APP_DIR"

if [[ ! -f "ezScrum.ini" || ! -f "server.conf" ]]; then
  echo "[ERROR] ezScrum.ini or server.conf not found. Please run ./setup.sh first." >&2
  exit 1
fi

JETTY_HOST="0.0.0.0"
JETTY_PORT="8080"
CFG_JAVA_HOME=""
JVM_OPTS="-Xms256m -Xmx1024m"
USE_OS_SERVICE="false"
SERVICE_NAME="ezscrum"

while IFS= read -r line || [[ -n "$line" ]]; do
  line="${line%$'\r'}"
  [[ -z "$line" || "$line" =~ ^[[:space:]]*# ]] && continue
  k="${line%%=*}"
  v="${line#*=}"
  case "$k" in
    JETTY_HOST) JETTY_HOST="$v" ;;
    JETTY_PORT) JETTY_PORT="$v" ;;
    JAVA_HOME) CFG_JAVA_HOME="$v" ;;
    JVM_OPTS) JVM_OPTS="$v" ;;
    USE_OS_SERVICE) USE_OS_SERVICE="$v" ;;
    SERVICE_NAME) SERVICE_NAME="$v" ;;
  esac
done < "server.conf"

FOREGROUND=0
NO_SERVICE=0
if [[ "${1:-}" == "--foreground" || "${1:-}" == "-f" ]]; then
  FOREGROUND=1
elif [[ "${1:-}" == "--no-service" ]]; then
  NO_SERVICE=1
fi

if [[ "$FOREGROUND" -eq 0 && "$NO_SERVICE" -eq 0 && "$USE_OS_SERVICE" == "true" ]]; then
  if command -v systemctl >/dev/null 2>&1 && [[ -f "/etc/systemd/system/${SERVICE_NAME}.service" ]]; then
    SUDO_CMD=""
    [[ "${EUID:-$(id -u)}" -ne 0 ]] && command -v sudo >/dev/null 2>&1 && SUDO_CMD="sudo"
    if systemctl is-active --quiet "$SERVICE_NAME"; then
      echo "[INFO] ezScrum systemd service '${SERVICE_NAME}' is already active."
      echo "       URL : http://${JETTY_HOST}:${JETTY_PORT}/ezScrum"
      exit 0
    fi
    echo "Starting ezScrum via systemd service '${SERVICE_NAME}'..."
    $SUDO_CMD systemctl start "$SERVICE_NAME"
    echo "[OK] ezScrum systemd service '${SERVICE_NAME}' started."
    echo "     URL : http://${JETTY_HOST}:${JETTY_PORT}/ezScrum"
    echo "     Logs: $APP_DIR/logs/service-stderr.log (or: journalctl -u ${SERVICE_NAME} -f)"
    exit 0
  else
    echo "[WARN] Configured systemd service '${SERVICE_NAME}' is not installed. Falling back to background process."
    echo "       Re-run './setup.sh --install-service' to register the systemd unit."
  fi
fi

if [[ -n "$CFG_JAVA_HOME" ]]; then
  JAVA_HOME="$CFG_JAVA_HOME"
fi

JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"
if ! [[ -x "$JAVA_BIN" ]] && ! command -v "$JAVA_BIN" >/dev/null 2>&1; then
  echo "[ERROR] java not found at '$JAVA_BIN'. Please re-run ./setup.sh with a valid JDK 8 path." >&2
  exit 1
fi

CP="start.jar:lib/*:lib/Jetty/*:lib/tomcat5.5/*:WebContent/WEB-INF/lib/ant.jar:WebContent/WEB-INF/lib/ant-launcher.jar"
if [[ -n "${JAVA_HOME:-}" && -f "$JAVA_HOME/lib/tools.jar" ]]; then
  CP="$CP:$JAVA_HOME/lib/tools.jar"
fi

mkdir -p logs

if [[ "$FOREGROUND" -eq 1 ]]; then
  echo "Starting ezScrum v1.9.0 in foreground on http://${JETTY_HOST}:${JETTY_PORT}/ezScrum ..."
  # shellcheck disable=SC2086
  exec "$JAVA_BIN" $JVM_OPTS -Djetty.host="$JETTY_HOST" -Djetty.port="$JETTY_PORT" -cp "$CP" ntut.csie.ezScrum.web.JettyServer
fi

if [[ -f "ezscrum.pid" ]]; then
  OLD_PID="$(cat ezscrum.pid)"
  if [[ -n "$OLD_PID" ]] && kill -0 "$OLD_PID" 2>/dev/null; then
    echo "[WARN] ezScrum is already running (PID $OLD_PID). Run ./stop.sh first." >&2
    exit 1
  fi
  rm -f ezscrum.pid
fi

echo "Starting ezScrum v1.9.0 in background on http://${JETTY_HOST}:${JETTY_PORT}/ezScrum ..."
# shellcheck disable=SC2086
nohup "$JAVA_BIN" $JVM_OPTS -Djetty.host="$JETTY_HOST" -Djetty.port="$JETTY_PORT" -cp "$CP" ntut.csie.ezScrum.web.JettyServer \
  >> logs/jetty-console.log 2>&1 &
NEW_PID=$!
echo "$NEW_PID" > ezscrum.pid
echo "[OK] ezScrum started (PID $NEW_PID). Logs: $APP_DIR/logs/jetty-console.log"
