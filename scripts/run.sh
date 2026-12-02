#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT_DIR"
OUT_DIR="out/main"

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

find src -name "*.java" | sed 's/.*/"&"/' > "$OUT_DIR/sources.txt"
javac -encoding UTF-8 -d "$OUT_DIR" @"$OUT_DIR/sources.txt"
java -cp "$OUT_DIR" com.snake25d.Main
