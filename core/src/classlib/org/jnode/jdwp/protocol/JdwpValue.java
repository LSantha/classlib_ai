/*
 * Copyright (C) 2026 JNode.org
 *
 * This library is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation; either version 2.1 of the License, or
 * (at your option) any later version.
 */

package org.jnode.jdwp.protocol;

/**
 * A JDWP tagged value.
 */
public final class JdwpValue {
    public static final byte TAG_VOID = 86;        // 'V'
    public static final byte TAG_BOOLEAN = 90;     // 'Z'
    public static final byte TAG_BYTE = 66;        // 'B'
    public static final byte TAG_CHAR = 67;        // 'C'
    public static final byte TAG_SHORT = 83;       // 'S'
    public static final byte TAG_INT = 73;         // 'I'
    public static final byte TAG_LONG = 74;        // 'J'
    public static final byte TAG_FLOAT = 70;       // 'F'
    public static final byte TAG_DOUBLE = 68;      // 'D'
    public static final byte TAG_OBJECT = 76;      // 'L'
    public static final byte TAG_ARRAY = 91;       // '['
    public static final byte TAG_STRING = 115;     // 's'
    public static final byte TAG_THREAD = 116;     // 't'
    public static final byte TAG_THREAD_GROUP = 103; // 'g'
    public static final byte TAG_CLASS_LOADER = 108; // 'l'
    public static final byte TAG_CLASS_OBJECT = 99;  // 'c'

    public final byte tag;
    public final Object value;

    public JdwpValue(byte tag, Object value) {
        this.tag = tag;
        this.value = value;
    }

    @Override
    public String toString() {
        return "JdwpValue[tag=" + (char) tag + ", value=" + value + "]";
    }
}
