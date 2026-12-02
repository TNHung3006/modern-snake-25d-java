#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
OUT_DIR="$ROOT_DIR/out/test"

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

{
  [ -d "$ROOT_DIR/src" ] && find "$ROOT_DIR/src" -name "*.java"
  [ -d "$ROOT_DIR/test" ] && find "$ROOT_DIR/test" -name "*.java"
} > "$OUT_DIR/sources.txt"

javac -encoding UTF-8 -d "$OUT_DIR" @"$OUT_DIR/sources.txt"
java -cp "$OUT_DIR" com.snake25d.TestRunner
