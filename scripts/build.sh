#!/usr/bin/env bash

# Exit immediately if a command exits with a non-zero status
set -euo pipefail

# Get the root directory of the project
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "=== Building X-Aesthetic Android debug APK ==="

# Run the gradle task to assemble debug APK
./gradlew assembleDebug

APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
DEST_PATH="build/app.apk"

if [ -f "$APK_PATH" ]; then
    # Ensure build directory exists
    mkdir -p build
    
    # Copy the APK to the destination
    cp "$APK_PATH" "$DEST_PATH"
    
    echo ""
    echo "=== Build Successful! ==="
    echo "APK file generated and copied to:"
    echo "  $(pwd)/$DEST_PATH"
    echo ""
    echo "To install this APK directly onto your connected device, you can run:"
    echo "  adb install -r $DEST_PATH"
    echo ""
    echo "Or transfer the APK file to your phone and install it using a file manager (ensure 'Install from unknown sources' is enabled)."
else
    echo "Error: APK file was not found at $APK_PATH even though gradle finished successfully."
    exit 1
fi
