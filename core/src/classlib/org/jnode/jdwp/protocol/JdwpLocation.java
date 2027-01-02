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
 * A JDWP location: type tag, class id, method id and bytecode index.
 */
public final class JdwpLocation {
    public final byte typeTag;
    public final long classId;
    public final long methodId;
    public final long index;

    public JdwpLocation(byte typeTag, long classId, long methodId, long index) {
        this.typeTag = typeTag;
        this.classId = classId;
        this.methodId = methodId;
        this.index = index;
    }
}
