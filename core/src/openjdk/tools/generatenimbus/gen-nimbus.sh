#!/bin/sh
# Generate javax.swing.plaf.nimbus sources from the OpenJDK 8 skin.laf,
# mirroring GensrcSwing.gmk (TOOL_GENERATENIMBUS).
# usage: gen-nimbus.sh <classes-dir> <nimbus-src-dir> <gen-src-dir> <java>
set -e
CLASSES="$1"
NIMBUSSRC="$2"
GENSRC="$3"
JAVA="$4"
exec "$JAVA" -cp "$CLASSES" build.tools.generatenimbus.Generator \
    -skinFile "$NIMBUSSRC/skin.laf" \
    -buildDir "$GENSRC" \
    -resourcesDir "$NIMBUSSRC" \
    -packagePrefix javax.swing.plaf.nimbus \
    -lafName Nimbus
