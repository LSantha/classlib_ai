/*
 * Copyright (c) 1995, 2007, Oracle and/or its affiliates. All rights reserved.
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
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

package java.awt.peer;

import java.awt.*;

/**
 * The peer interfaces are intended only for use in porting
 * the AWT. They are not intended for use by application
 * developers, and developers should not implement peers
 * nor invoke any of the peer methods directly on the peer
 * instances.
 */
public interface WindowPeer extends ContainerPeer {
    void toFront();
    void toBack();
    void setAlwaysOnTop(boolean alwaysOnTop);
    void updateFocusableWindowState();
    boolean requestWindowFocus();
    void setModalBlocked(Dialog blocker, boolean blocked);
    void updateMinimumSize();
    void updateIconImages();

    //jnode speciffic
    //TODO create workaround and remove these methods
    void updateAlwaysOnTop();

    /**
     * Updates the native part of non-opaque window.
     *
     * @see Window#setBackground(Color)
     *
     * jnode: OpenJDK 7 addition, added verbatim to the JNode-ported peer
     * interface so the 7-level java.awt.Window compiles. JNode peers implement
     * it as a no-op.
     */
    void updateWindow();

    /**
     * Instructs the peer to update the position of the security warning.
     *
     * jnode: OpenJDK 7 addition, added verbatim (see updateWindow above).
     */
    void repositionSecurityWarning();

    /**
     * Sets the opacity of the window.
     *
     * jnode: OpenJDK 7 additions, verbatim signatures - the 7-level
     * java.awt.Window calls peer.setOpacity/setOpaque. JNode peers implement
     * them as no-ops (JNode has no compositing window manager support).
     */
    void setOpacity(float opacity);

    /**
     * Sets whether the window is opaque.
     */
    void setOpaque(boolean isOpaque);
}
