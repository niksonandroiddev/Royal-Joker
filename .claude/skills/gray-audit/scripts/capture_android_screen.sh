#!/usr/bin/env bash
set -euo pipefail

MODE="${1:-current}"
PACKAGE="${2:-com.proximabeta.mf.uamo}"
OUT_DIR="${3:-.artifacts/gray-audit}"
STAMP="$(date +%Y%m%d-%H%M%S)"

find_adb() {
  if [[ -n "${ADB:-}" && -x "${ADB}" ]]; then
    printf '%s\n' "${ADB}"
    return 0
  fi

  if command -v adb >/dev/null 2>&1; then
    command -v adb
    return 0
  fi

  local candidates=(
    "${ANDROID_HOME:-}/platform-tools/adb"
    "${ANDROID_SDK_ROOT:-}/platform-tools/adb"
    "$HOME/Library/Android/sdk/platform-tools/adb"
  )

  local candidate
  for candidate in "${candidates[@]}"; do
    if [[ -n "${candidate}" && -x "${candidate}" ]]; then
      printf '%s\n' "${candidate}"
      return 0
    fi
  done

  return 1
}

ADB_BIN="$(find_adb || true)"
if [[ -z "${ADB_BIN}" ]]; then
  echo "adb not found. Set ADB, ANDROID_HOME, or ANDROID_SDK_ROOT." >&2
  exit 1
fi

SERIAL="${ANDROID_SERIAL:-$("${ADB_BIN}" devices | awk 'NR > 1 && $2 == "device" { print $1; exit }')}"
if [[ -z "${SERIAL}" ]]; then
  echo "No connected device or emulator found." >&2
  exit 2
fi

run_adb() {
  "${ADB_BIN}" -s "${SERIAL}" "$@"
}

mkdir -p "${OUT_DIR}"

case "${MODE}" in
  launch)
    run_adb shell monkey -p "${PACKAGE}" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
    sleep 3
    ;;
  current)
    ;;
  wait)
    sleep "${WAIT_SECONDS:-3}"
    ;;
  *)
    echo "Usage: $0 [launch|current|wait] [package] [out-dir]" >&2
    exit 64
    ;;
esac

OUT_FILE="${OUT_DIR}/${MODE}-${STAMP}.png"
META_FILE="${OUT_DIR}/${MODE}-${STAMP}.txt"

run_adb exec-out screencap -p > "${OUT_FILE}"
run_adb shell dumpsys window windows > "${META_FILE}" || true

printf '%s\n' "${OUT_FILE}"
printf '%s\n' "${META_FILE}"
