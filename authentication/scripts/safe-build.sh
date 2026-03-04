#!/usr/bin/env bash
# Safe build script: runs mvn package (or mvnw package), updates .last_successful_build on success
# On failure, optionally revert to last successful build recorded in .last_successful_build
set -euo pipefail
REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_ROOT"
MVN_CMD="./mvnw"
if ! [ -x "$MVN_CMD" ]; then MVN_CMD="mvn"; fi
LAST_FILE="$REPO_ROOT/.last_successful_build"

# Run build
if $MVN_CMD -DskipTests package; then
  echo "BUILD SUCCESS"
  git rev-parse --verify HEAD > "$LAST_FILE"
  echo "Recorded last successful build: $(cat "$LAST_FILE")"
  exit 0
else
  echo "BUILD FAILED"
  if [ -f "$LAST_FILE" ]; then
    LASTSHA=$(cat "$LAST_FILE")
    echo "Reverting to last successful commit $LASTSHA"
    git reset --hard "$LASTSHA"
    git clean -fd
    echo "Reverted to $LASTSHA"
    exit 1
  else
    echo "No last successful build recorded; nothing to revert"
    exit 1
  fi
fi
