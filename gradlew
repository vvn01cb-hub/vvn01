#!/usr/bin/env sh
# VVN01 Gradle bootstrap launcher; downloads pinned Gradle when not cached.
set -eu
GRADLE_VERSION="9.0.0"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
DIST_DIR="$GRADLE_USER_HOME/wrapper/dists/vvn01-gradle-$GRADLE_VERSION"
GRADLE_BIN="$DIST_DIR/gradle-$GRADLE_VERSION/bin/gradle"
if [ ! -x "$GRADLE_BIN" ]; then
  command -v java >/dev/null 2>&1 || { echo 'ERROR: Install JDK 17+ first.' >&2; exit 1; }
  command -v curl >/dev/null 2>&1 || { echo 'ERROR: curl is required.' >&2; exit 1; }
  command -v unzip >/dev/null 2>&1 || { echo 'ERROR: unzip is required.' >&2; exit 1; }
  mkdir -p "$DIST_DIR"
  TMP_ZIP="$DIST_DIR/gradle-$GRADLE_VERSION-bin.zip"
  curl -fL --retry 3 "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$TMP_ZIP"
  unzip -q -o "$TMP_ZIP" -d "$DIST_DIR"
  rm -f "$TMP_ZIP"
fi
exec "$GRADLE_BIN" "$@"
