#!/bin/sh
# Generate the java.nio and java.nio.channels exception classes from the
# vendored OpenJDK 8 genExceptions.sh and its spec files (GensrcExceptions.gmk).
# Usage: gen-exceptions.sh <tool-dir> <gen-src-root> [sh]
set -e

TOOL_DIR="$1"
OUT="$2"
SH_CMD="${3:-sh}"

mkdir -p "$OUT/java/nio" "$OUT/java/nio/channels"
export SH="$SH_CMD"
export NAWK="${NAWK:-awk}"
export SCRIPTS="$TOOL_DIR"

"$SH_CMD" "$TOOL_DIR/genExceptions.sh" "$TOOL_DIR/nio-exceptions" "$OUT/java/nio" > /dev/null
"$SH_CMD" "$TOOL_DIR/genExceptions.sh" "$TOOL_DIR/nio-channels-exceptions" "$OUT/java/nio/channels" > /dev/null
mkdir -p "$OUT/java/nio/charset"
"$SH_CMD" "$TOOL_DIR/genExceptions.sh" "$TOOL_DIR/charset/exceptions" "$OUT/java/nio/charset" > /dev/null
