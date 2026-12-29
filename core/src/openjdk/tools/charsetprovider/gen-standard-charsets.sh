#!/bin/sh
# Generate sun.nio.cs.StandardCharsets with the OpenJDK 8 genCharsetProvider.sh
# and the standard-charsets spec (GensrcCharsetMapping.gmk).
# Usage: gen-standard-charsets.sh <hasher-classes> <tool-dir> <gen-src-root> [java-cmd]
set -e

HASHER_CLASSES="$1"
TOOL_DIR="$2"
OUT="$3"
JAVA_CMD="${4:-java}"

mkdir -p "$OUT/sun/nio/cs"
export NAWK="${NAWK:-awk}"
export TEMPDIR="$OUT"
export SH=sh
export HASHER="$JAVA_CMD -cp $HASHER_CLASSES build.tools.hasher.Hasher"
export SCRIPTS="$TOOL_DIR"

sh "$TOOL_DIR/genCharsetProvider.sh" "$TOOL_DIR/standard-charsets" "$OUT/sun/nio/cs"
