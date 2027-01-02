#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

JAVA_EXE="${EZSCRUM_JAVA_HOME:+${EZSCRUM_JAVA_HOME}/bin/java}"
if [[ -z "${JAVA_EXE}" ]]; then
    if [[ -x "./jre/bin/java" ]]; then
        JAVA_EXE="./jre/bin/java"
    elif [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/java" ]]; then
        JAVA_EXE="${JAVA_HOME}/bin/java"
    else
        JAVA_EXE="java"
    fi
fi

mkdir -p logs
echo "Starting ezScrum Backend v${project.version} using ${JAVA_EXE} ..."
nohup "${JAVA_EXE}" -cp "libs/*" com.ezscrum.EzScrumApplication >/dev/null 2>&1 &
echo $! > ezscrum-backend.pid
echo "Started PID: $(cat ezscrum-backend.pid)"