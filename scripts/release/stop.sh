#!/usr/bin/env bash
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$APP_DIR"

USE_OS_SERVICE="false"
SERVICE_NAME="ezscrum"
if [[ -f "server.conf" ]]; then
  while IFS= read -r line || [[ -n "$line" ]]; do
    line="${line%$'\r'}"
    [[ -z "$line" || "$line" =~ ^[[:space:]]*# ]] && continue
    k="${line%%=*}"
    v="${line#*=}"
    case "$k" in
      USE_OS_SERVICE) USE_OS_SERVICE="$v" ;;
      SERVICE_NAME) SERVICE_NAME="$v" ;;
    esac
  done < "server.conf"
fi

if [[ "$USE_OS_SERVICE" == "true" ]] && command -v systemctl >/dev/null 2>&1 && [[ -f "/etc/systemd/system/${SERVICE_NAME}.service" ]]; then
  SUDO_CMD=""
  [[ "${EUID:-$(id -u)}" -ne 0 ]] && command -v sudo >/dev/null 2>&1 && SUDO_CMD="sudo"
  if ! systemctl is-active --quiet "$SERVICE_NAME"; then
    echo "[INFO] ezScrum systemd service '${SERVICE_NAME}' is already stopped."
    exit 0
  fi
  echo "Stopping ezScrum systemd service '${SERVICE_NAME}'..."
  $SUDO_CMD systemctl stop "$SERVICE_NAME"
  echo "[OK] ezScrum systemd service '${SERVICE_NAME}' stopped."
  exit 0
fi

if [[ ! -f "ezscrum.pid" ]]; then
  echo "[INFO] ezscrum.pid not found. ezScrum does not appear to be running."
  exit 0
fi

PID="$(cat ezscrum.pid)"
if [[ -z "$PID" ]]; then
  rm -f ezscrum.pid
  echo "[INFO] Empty PID file removed."
  exit 0
fi

if ! kill -0 "$PID" 2>/dev/null; then
  rm -f ezscrum.pid
  echo "[INFO] Process $PID is not running. Cleaned up stale PID file."
  exit 0
fi

echo "Stopping ezScrum (PID $PID)..."
kill "$PID"
for _ in $(seq 1 15); do
  if ! kill -0 "$PID" 2>/dev/null; then
    rm -f ezscrum.pid
    echo "[OK] ezScrum (PID $PID) stopped."
    exit 0
  fi
  sleep 1
done

echo "[WARN] Graceful shutdown timed out, sending SIGKILL to PID $PID..."
kill -9 "$PID" 2>/dev/null || true
rm -f ezscrum.pid
echo "[OK] ezScrum (PID $PID) force-stopped."
