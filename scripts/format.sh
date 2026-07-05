#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

echo "No formatter task is configured yet."
echo "Use Android Studio's Reformat Code for now, or add a formatter plugin in a future setup task."
