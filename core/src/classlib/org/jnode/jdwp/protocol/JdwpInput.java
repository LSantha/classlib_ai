/*
 * Copyright (C) 2026 JNode.org
 *
 * This library is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation; either version 2.1 of the License, or
 * (at your option) any later version.
 */

package org.jnode.jdwp.protocol;

import java.nio.charset.StandardCharsets;

/**
 * A simple big-endian reader for JDWP packets.
 */
public final class JdwpInput {
    private final byte[] data;
    private int pos;

    public JdwpInput(byte[] data) {
        this(data, 0);
    }

    public JdwpInput(byte[] data, int offset) {
        this.data = data;
        this.pos = offset;
    }

    public int position() {
        return pos;
    }

    public int remaining() {
        return data.length - pos;
    }

    public byte readByte() {
        return data[pos++];
    }

    public boolean readBoolean() {
        return readByte() != 0;
    }

    public int readInt() {
        int v = ((data[pos] & 0xff) << 24)
              | ((data[pos + 1] & 0xff) << 16)
              | ((data[pos + 2] & 0xff) << 8)
              | (data[pos + 3] & 0xff);
        pos += 4;
        return v;
    }

    public long readLong() {
        long hi = readInt() & 0xffffffffL;
        long lo = readInt() & 0xffffffffL;
        return (hi << 32) | lo;
    }

    public long readId() {
        return readLong();
    }

    public String readString() {
        int len = readInt();
        if (len < 0) {
            return null;
        }
        String s = new String(data, pos, len, StandardCharsets.UTF_8);
        pos += len;
        return s;
    }

    public JdwpLocation readLocation() {
        byte tag = readByte();
        long classId = readId();
        long methodId = readId();
        long index = readLong();
        return new JdwpLocation(tag, classId, methodId, index);
    }

    public JdwpTaggedObject readTaggedObject() {
        byte tag = readByte();
        long id = readId();
        return new JdwpTaggedObject(tag, id);
    }

    public JdwpValue readValue() {
        byte tag = readByte();
        return readValueBody(tag);
    }

    public JdwpValue readUntaggedValue() {
        // Untagged values only appear in an array region context; this
        // fallback treats the payload as a tagged value for now.
        return readValue();
    }

    public JdwpValue[] readArrayRegion() {
        int count = readInt();
        JdwpValue[] values = new JdwpValue[count];
        for (int i = 0; i < count; i++) {
            values[i] = readUntaggedValue();
        }
        return values;
    }

    private JdwpValue readValueBody(byte tag) {
        switch (tag) {
            case JdwpValue.TAG_VOID:
                return new JdwpValue(tag, null);
            case JdwpValue.TAG_BOOLEAN:
                return new JdwpValue(tag, readBoolean());
            case JdwpValue.TAG_BYTE:
                return new JdwpValue(tag, readByte());
            case JdwpValue.TAG_CHAR:
                return new JdwpValue(tag, (char) readInt());
            case JdwpValue.TAG_SHORT:
                return new JdwpValue(tag, (short) readInt());
            case JdwpValue.TAG_INT:
                return new JdwpValue(tag, readInt());
            case JdwpValue.TAG_LONG:
                return new JdwpValue(tag, readLong());
            case JdwpValue.TAG_FLOAT:
                return new JdwpValue(tag, Float.intBitsToFloat(readInt()));
            case JdwpValue.TAG_DOUBLE:
                return new JdwpValue(tag, Double.longBitsToDouble(readLong()));
            case JdwpValue.TAG_ARRAY:
            case JdwpValue.TAG_OBJECT:
            case JdwpValue.TAG_STRING:
            case JdwpValue.TAG_THREAD:
            case JdwpValue.TAG_THREAD_GROUP:
            case JdwpValue.TAG_CLASS_LOADER:
            case JdwpValue.TAG_CLASS_OBJECT:
                return new JdwpValue(tag, readId());
            default:
                throw new IllegalArgumentException("Unknown JDWP value tag " + tag);
        }
    }
}
