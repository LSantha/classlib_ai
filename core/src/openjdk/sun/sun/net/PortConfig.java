/*
 * Copyright (c) 2013, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License
 * version 2 along with this work; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

package sun.net;

/**
 * Determines the ephemeral port range in use on this system.
 * If this cannot be determined, then the default settings
 * of the OS are returned.
 *
 * @vm-specific JNode: upstream PortConfig is a per-OS platform file
 * (solaris/windows/macosx) with native getLower0()/getUpper0() and an
 * os.name dispatch that throws InternalError on unknown systems. JNode
 * has no such natives, so this adaptation returns the usual Linux
 * ephemeral defaults; SocketPermission's
 * jdk.net.ephemeralPortRange.* properties still take precedence.
 */
public final class PortConfig {

    private static final int defaultLower = 32768;
    private static final int defaultUpper = 61000;
    private final static int upper = defaultUpper;
    private final static int lower = defaultLower;

    private PortConfig() {}

    public static int getLower() {
        return lower;
    }

    public static int getUpper() {
        return upper;
    }
}
