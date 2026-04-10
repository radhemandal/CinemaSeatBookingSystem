#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  Cinema Seat Booking System – Build & Run Script (Linux / macOS)
#  Author: Radhe Kumar Mandal | ID: 2541151
# ─────────────────────────────────────────────────────────────────────────────
set -e

# ── CONFIGURE THESE PATHS ────────────────────────────────────────────────────
JAVAFX_SDK="${HOME}/javafx-sdk-21"          # path to JavaFX SDK root
MYSQL_JAR="lib/mysql-connector-j-8.3.0.jar" # path to MySQL connector JAR
# ─────────────────────────────────────────────────────────────────────────────

SRC_DIR="src"
OUT_DIR="out"
MAIN_CLASS="cinema.Main"

echo "==> Compiling..."
mkdir -p "$OUT_DIR"

find "$SRC_DIR" -name "*.java" > sources.txt

javac \
  --module-path "${JAVAFX_SDK}/lib" \
  --add-modules javafx.controls \
  -cp "${MYSQL_JAR}" \
  -d "$OUT_DIR" \
  @sources.txt

rm sources.txt
echo "==> Compilation successful."

echo "==> Launching application..."
java \
  --module-path "${JAVAFX_SDK}/lib" \
  --add-modules javafx.controls \
  --add-opens javafx.controls/com.sun.javafx.scene.control.behavior=ALL-UNNAMED \
  --add-opens javafx.base/com.sun.javafx.event=ALL-UNNAMED \
  -cp "${OUT_DIR}:${MYSQL_JAR}" \
  "$MAIN_CLASS"
