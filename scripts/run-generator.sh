#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
STREAMING_DIR="${STREAM_INPUT_DIR:-${REPO_ROOT}/data}"

mkdir -p "${STREAMING_DIR}"

echo "Generating synthetic log CSV batches into ${STREAMING_DIR} every 5 seconds (Ctrl+C to stop)..."
while true; do
  mylogfile="mylogfile_$(date +%s).csv"
  python3 "${SCRIPT_DIR}/log-generator.py" > "${STREAMING_DIR}/${mylogfile}.tmp"
  mv "${STREAMING_DIR}/${mylogfile}.tmp" "${STREAMING_DIR}/${mylogfile}"
  echo "${mylogfile} generated"
  sleep 5
done
