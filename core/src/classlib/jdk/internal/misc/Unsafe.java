/*
 * $Id$
 *
 * Copyright (C) 2003-2026 JNode.org
 *
 * This library is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation; either version 2.1 of the License, or
 * (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this library; If not, write to the Free Software Foundation, Inc.,
 * 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA.
 */

package jdk.internal.misc;

import java.lang.reflect.Array;

/**
 * Compatibility shim for OpenJDK 9 code that imports
 * {@code jdk.internal.misc.Unsafe}.  JNode's VM primitive is still
 * {@link sun.misc.Unsafe}; this class delegates to it and implements the
 * small set of extra JDK 9 methods needed by early imports (Marlin).
 */
public final class Unsafe {

    private static final sun.misc.Unsafe UNSAFE = sun.misc.Unsafe.getUnsafe();
    private static final Unsafe THE_ONE = new Unsafe();

    public static final int ARRAY_INT_INDEX_SCALE =
            sun.misc.Unsafe.ARRAY_INT_INDEX_SCALE;

    private Unsafe() {
    }

    public static Unsafe getUnsafe() {
        return THE_ONE;
    }

    public long allocateMemory(long bytes) {
        return UNSAFE.allocateMemory(bytes);
    }

    public long reallocateMemory(long address, long bytes) {
        return UNSAFE.reallocateMemory(address, bytes);
    }

    public void freeMemory(long address) {
        UNSAFE.freeMemory(address);
    }

    public void setMemory(long address, long bytes, byte value) {
        UNSAFE.setMemory(null, address, bytes, value);
    }

    public byte getByte(long address) {
        return UNSAFE.getByte(address);
    }

    public void putByte(long address, byte x) {
        UNSAFE.putByte(address, x);
    }

    public int getInt(long address) {
        return UNSAFE.getInt(address);
    }

    public void putInt(long address, int x) {
        UNSAFE.putInt(address, x);
    }

    // @vm-specific: JDK 9 adds this allocation helper; plain reflection array
    // allocation is the equivalent on the JNode VM.
    public Object allocateUninitializedArray(Class<?> componentType,
                                             int length) {
        if (!componentType.isPrimitive()) {
            throw new IllegalArgumentException("Component type must be primitive");
        }
        return Array.newInstance(componentType, length);
    }
}
