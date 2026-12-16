#!/usr/bin/env bash
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$APP_DIR"

JETTY_HOST="0.0.0.0"
JETTY_PORT="8080"
USE_OS_SERVICE="false"
SERVICE_NAME="ezscrum"

if [[ -f "server.conf" ]]; then
  while IFS= read -r line || [[ -n "$line" ]]; do
    line="${line%$'\r'}"
    [[ -z "$line" || "$line" =~ ^[[:space:]]*# ]] && continue
    k="${line%%=*}"
    v="${line#*=}"
    case "$k" in
      JETTY_HOST) JETTY_HOST="$v" ;;
      JETTY_PORT) JETTY_PORT="$v" ;;
      USE_OS_SERVICE) USE_OS_SERVICE="$v" ;;
      SERVICE_NAME) SERVICE_NAME="$v" ;;
    esac
  done < "server.conf"
fi

echo "=============================================="
echo "  ezScrum v1.9.0 Service Status"
echo "=============================================="
echo "Install Dir    : $APP_DIR"
echo "Configured URL : http://${JETTY_HOST}:${JETTY_PORT}/ezScrum"
echo "OS Service Mode: ${USE_OS_SERVICE} (Name: ${SERVICE_NAME})"

if command -v systemctl >/dev/null 2>&1 && [[ -f "/etc/systemd/system/${SERVICE_NAME}.service" ]]; then
  ACTIVE_STATE="$(systemctl is-active "$SERVICE_NAME" 2>/dev/null || true)"
  ENABLED_STATE="$(systemctl is-enabled "$SERVICE_NAME" 2>/dev/null || true)"
  MAIN_PID="$(systemctl show -p MainPID --value "$SERVICE_NAME" 2>/dev/null || echo 0)"
  echo "Service State  : ${ACTIVE_STATE:-unknown} (Boot Auto-Start: ${ENABLED_STATE:-unknown}, MainPID: ${MAIN_PID})"
else
  echo "Service State  : Not registered"
fi

if [[ -f "ezscrum.pid" ]]; then
  PID="$(cat ezscrum.pid)"
  if [[ -n "$PID" ]] && kill -0 "$PID" 2>/dev/null; then
    echo "PID Process    : RUNNING (PID $PID)"
  else
    echo "PID Process    : NOT RUNNING (stale ezscrum.pid: $PID)"
  fi
fi
echo "Logs Dir       : $APP_DIR/logs"
