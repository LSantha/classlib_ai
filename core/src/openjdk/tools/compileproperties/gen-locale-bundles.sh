#!/bin/sh
# Generate the sun.util.resources locale bundle classes from their
# .properties sources with the OpenJDK 8 CompileProperties tool
# (jdk/make/gensrc/GensrcProperties.gmk, the SUN_UTIL group: superclass
# sun.util.resources.LocaleNamesBundle).  The .properties files are already
# part of the classlib source tree (core/src/openjdk/sun/sun/util/resources).
#
# Usage: gen-locale-bundles.sh <tool-classes-dir> <resources-dir> <output-dir> [java-cmd]
#   <tool-classes-dir> : dir containing the compiled
#                        build.tools.compileproperties.CompileProperties
#   <resources-dir>    : core/src/openjdk/sun/sun/util/resources
#   <output-dir>       : gen-src dir; writes sun/util/resources/**
#   <java-cmd>         : JVM used to run the generator; defaults to java.
set -e

TOOL_CLASSES="$1"
RES="$2"
OUT="$3"
JAVA_CMD="${4:-java}"

# Start from a clean tree so stale generated files cannot leak into a build.
# Only the locale output subtree is cleared (gen-src also holds java.nio
# buffers and the charsets).
rm -rf "$OUT/sun/util/resources"
mkdir -p "$OUT/sun/util/resources"

CMDFILE="$OUT/.compile-properties.cmdline"
: > "$CMDFILE"

# One -compile line per .properties; the output path determines the package
# and class name, the superclass is the locale bundle base.
find "$RES" -name '*.properties' | sort | while read -r p; do
    rel="${p#$RES/}"
    javaout="$OUT/sun/util/resources/${rel%.properties}.java"
    mkdir -p "$(dirname "$javaout")"
    echo "-compile $p $javaout sun.util.resources.LocaleNamesBundle"
done >> "$CMDFILE"

"$JAVA_CMD" -cp "$TOOL_CLASSES" build.tools.compileproperties.CompileProperties \
    -quiet "@$CMDFILE"
rm -f "$CMDFILE"
