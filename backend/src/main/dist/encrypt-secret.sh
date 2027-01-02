#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if [[ $# -lt 1 ]]; then
    echo "Usage: ./encrypt-secret.sh <plaintext-secret>"
    exit 1
fi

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

"${JAVA_EXE}" -cp "libs/*" com.ezscrum.EzScrumApplication --encrypt-secret "$1"