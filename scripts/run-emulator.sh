#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
ADB_BIN="${SDK_DIR}/platform-tools/adb"
EMULATOR_BIN="${SDK_DIR}/emulator/emulator"

if [[ ! -x "$ADB_BIN" ]]; then
  ADB_BIN="$(command -v adb || true)"
fi
if [[ ! -x "$EMULATOR_BIN" ]]; then
  EMULATOR_BIN="$(command -v emulator || true)"
fi

if [[ -z "$ADB_BIN" ]]; then
  echo "Error: 'adb' no encontrado. Configura ANDROID_HOME o instala Android SDK platform-tools." >&2
  exit 1
fi

AVD_NAME="${1:-}"
ROUTE="${2:-}"

is_device_ready() {
  "$ADB_BIN" devices | awk 'NR>1 && $2=="device" {found=1} END {exit !found}'
}

if ! is_device_ready; then
  if [[ -z "$EMULATOR_BIN" ]]; then
    echo "Error: no hay emulador activo y 'emulator' no se encontró en PATH ni en $SDK_DIR." >&2
    exit 1
  fi

  if [[ -z "$AVD_NAME" ]]; then
    AVD_NAME="$("$EMULATOR_BIN" -list-avds | head -n 1)"
  fi

  if [[ -z "$AVD_NAME" ]]; then
    echo "Error: no hay AVDs creados. Crea uno en Android Studio (Device Manager)." >&2
    exit 1
  fi

  echo "Iniciando emulador Android: $AVD_NAME..."
  nohup "$EMULATOR_BIN" -avd "$AVD_NAME" -netdelay none -netspeed full >/dev/null 2>&1 &

  echo "Esperando a que el emulador termine de arrancar..."
  "$ADB_BIN" wait-for-device
  until [[ "$("$ADB_BIN" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; do
    sleep 2
  done
  echo "Emulador listo."
else
  echo "Dispositivo/emulador Android detectado:"
  "$ADB_BIN" devices | awk 'NR>1 && $2=="device" {print "  - " $1}'
fi

cd "$PROJECT_DIR"
echo "Compilando e instalando :app:installDebug..."
./gradlew :app:installDebug

echo "Lanzando com.wavey.app/.MainActivity..."
if [[ -n "$ROUTE" ]]; then
  "$ADB_BIN" shell am start -n com.wavey.app/.MainActivity --es route "$ROUTE"
else
  "$ADB_BIN" shell am start -n com.wavey.app/.MainActivity
fi
