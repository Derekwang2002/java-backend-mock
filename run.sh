#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
OUT_DIR="$ROOT_DIR/build/classes"

rm -rf "$ROOT_DIR/build"
mkdir -p "$OUT_DIR"

find "$ROOT_DIR/src/main/java" "$ROOT_DIR/src/test/java" -name '*.java' -print0 \
  | xargs -0 javac -d "$OUT_DIR"

echo "== Running tests =="
java -ea -cp "$OUT_DIR" example.FrameworkTest

echo
echo "== Running demo =="
java -cp "$OUT_DIR" example.DemoApplication

