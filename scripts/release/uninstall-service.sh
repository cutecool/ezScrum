#!/usr/bin/env bash
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$APP_DIR"

SERVICE_NAME="ezscrum"
if [[ -f "server.conf" ]]; then
  while IFS= read -r line || [[ -n "$line" ]]; do
    line="${line%$'\r'}"
    [[ -z "$line" || "$line" =~ ^[[:space:]]*# ]] && continue
    k="${line%%=*}"
    v="${line#*=}"
    case "$k" in
      SERVICE_NAME) SERVICE_NAME="$v" ;;
    esac
  done < "server.conf"
fi
if [[ -n "${1:-}" ]]; then
  SERVICE_NAME="$1"
fi

SUDO_CMD=""
if [[ "${EUID:-$(id -u)}" -ne 0 ]]; then
  if command -v sudo >/dev/null 2>&1; then
    SUDO_CMD="sudo"
  else
    echo "[ERROR] root or sudo privileges are required to uninstall systemd service '${SERVICE_NAME}'." >&2
    exit 1
  fi
fi

UNIT_PATH="/etc/systemd/system/${SERVICE_NAME}.service"
if command -v systemctl >/dev/null 2>&1 && [[ -f "$UNIT_PATH" ]]; then
  echo "Stopping and removing systemd service '${SERVICE_NAME}'..."
  $SUDO_CMD systemctl stop "$SERVICE_NAME" 2>/dev/null || true
  $SUDO_CMD systemctl disable "$SERVICE_NAME" 2>/dev/null || true
  $SUDO_CMD rm -f "$UNIT_PATH"
  $SUDO_CMD systemctl daemon-reload
  echo "[OK] systemd service '${SERVICE_NAME}' uninstalled."
else
  echo "[INFO] systemd service unit not found at ${UNIT_PATH}."
fi

if [[ -f "server.conf" ]]; then
  if grep -q '^USE_OS_SERVICE=' server.conf; then
    sed -i.bak 's/^USE_OS_SERVICE=.*/USE_OS_SERVICE=false/' server.conf && rm -f server.conf.bak
  else
    echo "USE_OS_SERVICE=false" >> server.conf
  fi
  echo "[OK] Updated server.conf (USE_OS_SERVICE=false)."
fi
