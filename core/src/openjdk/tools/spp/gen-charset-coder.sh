#!/bin/sh
# Generate CharsetDecoder/CharsetEncoder from Charset-X-Coder.java.template
# with the vendored SPP tool (GensrcCharsetCoder.gmk).
# usage: gen-charset-coder.sh <spp-classes-dir> <template> <out-dir> <java>
set -e

CLASSES="$1"
TEMPLATE="$2"
OUT="$3"
JAVA="$4"

mkdir -p "$OUT"

"$JAVA" -cp "$CLASSES" build.tools.spp.Spp \
    -Kdecoder \
    -DA=A -Da=a -DCode=Decode -Dcode=decode \
    '-DitypesPhrase=bytes in a specific charset' \
    '-DotypesPhrase=sixteen-bit Unicode characters' \
    -Ditype=byte -Dotype=character -DItype=Byte -DOtype=Char \
    -Dcoder=decoder -DCoder=Decoder -Dcoding=decoding -DOtherCoder=Encoder \
    -DreplTypeName=string \
    '-DdefaultRepl="\\uFFFD"' \
    '-DdefaultReplName=<tt>"\&#92;uFFFD"<\/tt>' \
    -DreplType=String -DreplFQType=java.lang.String -DreplLength='length()' \
    -DItypesPerOtype=CharsPerByte \
    '-DnotLegal=not legal for this charset' \
    '-Dotypes-per-itype=chars-per-byte' \
    '-DoutSequence=Unicode character' \
    < "$TEMPLATE" > "$OUT/CharsetDecoder.java"

"$JAVA" -cp "$CLASSES" build.tools.spp.Spp \
    -Kencoder \
    -DA=An -Da=an -DCode=Encode -Dcode=encode \
    '-DitypesPhrase=sixteen-bit Unicode characters' \
    '-DotypesPhrase=bytes in a specific charset' \
    -Ditype=character -Dotype=byte -DItype=Char -DOtype=Byte \
    -Dcoder=encoder -DCoder=Encoder -Dcoding=encoding -DOtherCoder=Decoder \
    '-DreplTypeName=byte array' \
    "-DdefaultRepl=new byte[] { (byte)'?' }" \
    '-DdefaultReplName=<tt>{<\/tt>\&nbsp;<tt>(byte)'\''\?'\''<\/tt>\&nbsp;<tt>}<\/tt>' \
    '-DreplType=byte[]' \
    '-DreplFQType=byte[]' \
    -DreplLength=length \
    -DItypesPerOtype=BytesPerChar \
    '-DnotLegal=not a legal sixteen-bit Unicode sequence' \
    '-Dotypes-per-itype=bytes-per-char' \
    '-DoutSequence=byte sequence in the given charset' \
    < "$TEMPLATE" > "$OUT/CharsetEncoder.java"
