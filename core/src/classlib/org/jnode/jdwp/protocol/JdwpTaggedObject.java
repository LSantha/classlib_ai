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
 * A tagged object reference (tag byte plus object id).
 */
public final class JdwpTaggedObject {
    public final byte tag;
    public final long id;

    public JdwpTaggedObject(byte tag, long id) {
        this.tag = tag;
        this.id = id;
    }
}
