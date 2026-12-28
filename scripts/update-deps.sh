#!/usr/bin/env bash
# FinFlow Dependency Update Script (Linux / macOS)
# Usage: ./scripts/update-deps.sh
set -euo pipefail

CATALOG_PATH="gradle/libs.versions.toml"
if [[ ! -f "$CATALOG_PATH" ]]; then
  echo "Error: Could not find $CATALOG_PATH" >&2
  exit 1
fi

echo "Step 1: Refreshing Gradle dependency cache..."
./gradlew :app:dependencies --configuration releaseRuntimeClasspath --refresh-dependencies > /dev/null

echo "Step 2: Current versions in $CATALOG_PATH:"
awk '/^\[versions\]/{flag=1; next} /^\[/{flag=0} flag && /=/{print "  " $0}' "$CATALOG_PATH"

echo ""
echo "Step 3: Checking Gradle wrapper version..."
./gradlew --version | grep "Gradle " || true

echo ""
echo "Done. Edit $CATALOG_PATH to bump versions, then run:"
echo "  ./gradlew testDebugUnitTest assembleRelease"
