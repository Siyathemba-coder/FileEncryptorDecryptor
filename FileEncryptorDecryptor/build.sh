#!/usr/bin/env bash
# build.sh — Compile and optionally run the File Encryptor/Decryptor
set -euo pipefail

SRC_DIR="src"
OUT_DIR="out"
MAIN_CLASS="com.fileencryptor.Main"
TEST_CLASS="com.fileencryptor.FileEncryptorTest"
JAR_NAME="FileEncryptorDecryptor.jar"

# ── Compile ──────────────────────────────────────────────────────────────── #
echo "[1/3] Compiling sources..."
mkdir -p "$OUT_DIR"
find "$SRC_DIR" -name "*.java" | xargs javac -d "$OUT_DIR" -source 17 -target 17
echo "      Done."

# ── Package JAR ──────────────────────────────────────────────────────────── #
echo "[2/3] Packaging JAR..."
echo "Main-Class: $MAIN_CLASS" > manifest.txt
jar cfm "$JAR_NAME" manifest.txt -C "$OUT_DIR" .
rm manifest.txt
echo "      Created: $JAR_NAME"

# ── Run tests ────────────────────────────────────────────────────────────── #
echo "[3/3] Running tests..."
java -cp "$OUT_DIR" "$TEST_CLASS"

echo ""
echo "Build complete. Run the application with:"
echo "  java -jar $JAR_NAME"
