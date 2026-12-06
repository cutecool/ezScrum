#!/usr/bin/env bash
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$APP_DIR"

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
