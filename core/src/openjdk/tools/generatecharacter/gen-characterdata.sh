#!/bin/sh
# Generate the java.lang.CharacterData* sources with the OpenJDK 8
# GenerateCharacter tool (GensrcCharacterData.gmk).
# usage: gen-characterdata.sh <classes-dir> <tool-dir> <gen-src-dir> <java>
set -e

CLASSES="$1"
TOOL="$2"
OUT="$3"
JAVA="$4"

mkdir -p "$OUT/java/lang"

run() {
    name="$1"
    shift
    "$JAVA" -cp "$CLASSES" build.tools.generatecharacter.GenerateCharacter \
        "$@" \
        -template "$TOOL/templates/$name.java.template" \
        -spec "$TOOL/unicodedata/UnicodeData.txt" \
        -specialcasing "$TOOL/unicodedata/SpecialCasing.txt" \
        -proplist "$TOOL/unicodedata/PropList.txt" \
        -o "$OUT/java/lang/$name.java" -string
}

run CharacterDataLatin1 -usecharforbyte -latin1 8
run CharacterData00 -plane 0 -usecharforbyte 11 4 1
run CharacterData01 -plane 1 -usecharforbyte 11 4 1
run CharacterData02 -plane 2 -usecharforbyte 11 4 1
run CharacterData0E -plane 14 -usecharforbyte 11 4 1

cp "$TOOL/templates/CharacterDataUndefined.java.template" "$OUT/java/lang/CharacterDataUndefined.java"
cp "$TOOL/templates/CharacterDataPrivateUse.java.template" "$OUT/java/lang/CharacterDataPrivateUse.java"
