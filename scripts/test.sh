#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT_DIR"
OUT_DIR="out/test"

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

{
  [ -d src ] && find src -name "*.java"
  [ -d test ] && find test -name "*.java"
} | sed 's/.*/"&"/' > "$OUT_DIR/sources.txt"

javac -encoding UTF-8 -d "$OUT_DIR" @"$OUT_DIR/sources.txt"
java -cp "$OUT_DIR" com.snake25d.TestRunner
