#!/usr/bin/env bash
# Builds FunHouse (Debug), installs it on an attached iPhone and launches it.
# Usage: ./run-on-device.sh [device-udid]
# Without a UDID it uses the first connected physical device.
set -euo pipefail

cd "$(dirname "$0")/iosApp"

BUNDLE_ID="com.gepetto.gamescollection"
APP="build/dd/Build/Products/Debug-iphoneos/iosApp.app"

DEVICE="${1:-}"
if [[ -z "$DEVICE" ]]; then
  DEVICE=$(xcrun devicectl list devices 2>/dev/null \
    | awk '/connected/ && /physical/ { for (i = 1; i <= NF; i++) if ($i == "(UDID)") { print $(i-1); exit } }')
fi
if [[ -z "$DEVICE" ]]; then
  echo "No connected iPhone found. Plug it in, unlock it, or pass its UDID." >&2
  exit 1
fi
echo "Device: $DEVICE"

echo "Building..."
mkdir -p build
LOG="build/device-build.log"
if ! xcodebuild -project iosApp.xcodeproj -scheme iosApp -configuration Debug \
  -destination "id=$DEVICE" -derivedDataPath build/dd -allowProvisioningUpdates build > "$LOG" 2>&1; then
  grep -E "error:" "$LOG" | sort -u | head -20 >&2 || true
  echo "Build failed. Full log: $PWD/$LOG" >&2
  exit 1
fi
echo "Build succeeded."

echo "Installing..."
xcrun devicectl device install app --device "$DEVICE" "$APP"

echo "Launching..."
xcrun devicectl device process launch --device "$DEVICE" "$BUNDLE_ID"
