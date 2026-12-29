#!/bin/sh
# Generate the charset classes from the vendored OpenJDK 8 charsetmapping
# data (sbcs / extsbcs / dbcs / euctw / hkscs / sjis0213), mirroring
# jdk/make/gensrc/GensrcCharsetMapping.gmk.
#
# Usage: gen-charsets.sh <tool-classes-dir> <tool-src-dir> <output-dir> [java-cmd]
#   <tool-classes-dir> : dir containing the compiled build.tools.charsetmapping.*
#   <tool-src-dir>     : the tools/charsetmapping source dir (with the data/
#                        subdir and the EUC_TW/HKSCS generator sources)
#   <output-dir>       : gen-src dir; writes sun/nio/cs/** and
#                        sun/nio/cs/ext/**
#   <java-cmd>         : JVM used to run the generator; defaults to java.
set -e

TOOL_CLASSES="$1"
TOOL_SRC="$2"
OUT="$3"
JAVA_CMD="${4:-java}"

DATA="$TOOL_SRC/data"

# Start from a clean tree so stale generated files cannot leak into a build.
# Only the charset output subtree is cleared (gen-src also holds java.nio
# buffers and the locale bundles).
rm -rf "$OUT/sun/nio/cs"
mkdir -p "$OUT/sun/nio/cs/ext"

run() {
    "$JAVA_CMD" -cp "$TOOL_CLASSES" build.tools.charsetmapping.Main "$@" > /dev/null
}

# single-byte charsets (package sun.nio.cs)
run "$DATA" "$OUT/sun/nio/cs" sbcs
# extended single-byte / double-byte charsets + the mapping tables
run "$DATA" "$OUT/sun/nio/cs/ext" extsbcs
run "$DATA" "$OUT/sun/nio/cs/ext" dbcs
run "$DATA" "$OUT/sun/nio/cs/ext" euctw "$TOOL_SRC/EUC_TW.java"
run "$DATA" "$OUT/sun/nio/cs/ext" hkscs "$TOOL_SRC/HKSCS.java"
# the sjis0213 mapping data blob
"$JAVA_CMD" -cp "$TOOL_CLASSES" build.tools.charsetmapping.Main \
    "$DATA/sjis0213.map" "$OUT/sun/nio/cs/ext/sjis0213.dat" sjis0213
