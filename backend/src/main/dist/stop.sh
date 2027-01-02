#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if [[ ! -f ezscrum-backend.pid ]]; then
    echo "ezscrum-backend.pid not found."
    exit 0
fi

PID="$(cat ezscrum-backend.pid)"
echo "Stopping ezScrum Backend PID ${PID} ..."
kill "${PID}" 2>/dev/null || true
rm -f ezscrum-backend.pid
echo "Stopped."