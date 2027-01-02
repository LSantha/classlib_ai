/*
 * Copyright (C) 2026 JNode.org
 *
 * This library is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation; either version 2.1 of the License, or
 * (at your option) any later version.
 */

package org.jnode.jdwp.protocol;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * A simple big-endian writer for JDWP packets.
 */
public final class JdwpOutput {
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    public byte[] toByteArray() {
        return out.toByteArray();
    }

    public void writeByte(byte v) {
        out.write(v & 0xff);
    }

    public void writeBoolean(boolean v) {
        out.write(v ? 1 : 0);
    }

    public void writeInt(int v) {
        out.write((v >>> 24) & 0xff);
        out.write((v >>> 16) & 0xff);
        out.write((v >>> 8) & 0xff);
        out.write(v & 0xff);
    }

    public void writeLong(long v) {
        writeInt((int) (v >>> 32));
        writeInt((int) v);
    }

    public void writeId(long v) {
        writeLong(v);
    }

    public void writeString(String s) {
        if (s == null) {
            writeInt(-1);
            return;
        }
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        writeInt(bytes.length);
        out.write(bytes, 0, bytes.length);
    }

    public void writeLocation(JdwpLocation location) {
        writeByte(location.typeTag);
        writeId(location.classId);
        writeId(location.methodId);
        writeLong(location.index);
    }

    public void writeTaggedObject(JdwpTaggedObject obj) {
        writeByte(obj.tag);
        writeId(obj.id);
    }

    public void writeValue(JdwpValue value) {
        writeByte(value.tag);
        writeValueBody(value);
    }

    public void writeUntaggedValue(JdwpValue value) {
        writeValueBody(value);
    }

    public void writeArrayRegion(JdwpValue[] values) {
        writeInt(values.length);
        for (JdwpValue value : values) {
            writeUntaggedValue(value);
        }
    }

    private void writeValueBody(JdwpValue value) {
        switch (value.tag) {
            case JdwpValue.TAG_VOID:
                break;
            case JdwpValue.TAG_BOOLEAN:
                writeBoolean(((Boolean) value.value).booleanValue());
                break;
            case JdwpValue.TAG_BYTE:
                writeByte(((Byte) value.value).byteValue());
                break;
            case JdwpValue.TAG_CHAR:
                writeInt(((Character) value.value).charValue());
                break;
            case JdwpValue.TAG_SHORT:
                writeInt(((Short) value.value).shortValue());
                break;
            case JdwpValue.TAG_INT:
                writeInt(((Integer) value.value).intValue());
                break;
            case JdwpValue.TAG_LONG:
                writeLong(((Long) value.value).longValue());
                break;
            case JdwpValue.TAG_FLOAT:
                writeInt(Float.floatToIntBits(((Float) value.value).floatValue()));
                break;
            case JdwpValue.TAG_DOUBLE:
                writeLong(Double.doubleToLongBits(((Double) value.value).doubleValue()));
                break;
            case JdwpValue.TAG_ARRAY:
            case JdwpValue.TAG_OBJECT:
            case JdwpValue.TAG_STRING:
            case JdwpValue.TAG_THREAD:
            case JdwpValue.TAG_THREAD_GROUP:
            case JdwpValue.TAG_CLASS_LOADER:
            case JdwpValue.TAG_CLASS_OBJECT:
                writeId(((Long) value.value).longValue());
                break;
            default:
                throw new IllegalArgumentException("Unknown JDWP value tag " + value.tag);
        }
    }
}
