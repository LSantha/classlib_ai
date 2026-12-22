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

package sun.nio.ch;

import java.net.ProtocolFamily;
import java.net.SocketOption;
import java.net.SocketOptions;
import java.net.StandardSocketOptions;

/**
 * JNode variant of the socket option registry.
 * <p>
 * OpenJDK generates this class at build time from the platform option tables.
 * JNode's socket stack is keyed by the {@link SocketOptions} constants, so the
 * standard option names map onto those, with level 0 standing for the JNode
 * option layer (the level is part of the OpenJDK contract, the JNode natives
 * only look at the name).
 *
 * @vm-specific JNode-owned: OpenJDK generates this class at build time from
 *              the platform option tables, which the JNode build does not have.
 * @author JNode
 */
class SocketOptionRegistry {

    /**
     * Level value for all JNode options.
     */
    static final int JNODE_LEVEL = 0;

    /**
     * JNode name for IP_MULTICAST_TTL, which java.net.SocketOptions lacks.
     */
    static final int IP_MULTICAST_TTL = 0x7F01;

    private SocketOptionRegistry() {
    }

    /**
     * Finds the platform level/name of a socket option.
     *
     * @param name the option name
     * @param family the protocol family
     * @return the key, or null when the option is not known
     */
    static OptionKey findOption(SocketOption<?> name, ProtocolFamily family) {
        if (name == StandardSocketOptions.SO_RCVBUF) {
            return new OptionKey(JNODE_LEVEL, SocketOptions.SO_RCVBUF);
        }
        if (name == StandardSocketOptions.SO_SNDBUF) {
            return new OptionKey(JNODE_LEVEL, SocketOptions.SO_SNDBUF);
        }
        if (name == StandardSocketOptions.SO_REUSEADDR) {
            return new OptionKey(JNODE_LEVEL, SocketOptions.SO_REUSEADDR);
        }
        if (name == StandardSocketOptions.SO_KEEPALIVE) {
            return new OptionKey(JNODE_LEVEL, SocketOptions.SO_KEEPALIVE);
        }
        if (name == StandardSocketOptions.SO_LINGER) {
            return new OptionKey(JNODE_LEVEL, SocketOptions.SO_LINGER);
        }
        if (name == StandardSocketOptions.SO_BROADCAST) {
            return new OptionKey(JNODE_LEVEL, SocketOptions.SO_BROADCAST);
        }
        if (name == StandardSocketOptions.TCP_NODELAY) {
            return new OptionKey(JNODE_LEVEL, SocketOptions.TCP_NODELAY);
        }
        if (name == StandardSocketOptions.IP_TOS) {
            return new OptionKey(JNODE_LEVEL, SocketOptions.IP_TOS);
        }
        if (name == StandardSocketOptions.IP_MULTICAST_LOOP) {
            return new OptionKey(JNODE_LEVEL, SocketOptions.IP_MULTICAST_LOOP);
        }
        if (name == StandardSocketOptions.IP_MULTICAST_TTL) {
            return new OptionKey(JNODE_LEVEL, IP_MULTICAST_TTL);
        }
        if (name == StandardSocketOptions.IP_MULTICAST_IF) {
            return new OptionKey(JNODE_LEVEL, SocketOptions.IP_MULTICAST_IF2);
        }
        return null;
    }
}
