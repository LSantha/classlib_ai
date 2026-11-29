/*
 * Copyright (c) 2000, 2011, Oracle and/or its affiliates. All rights reserved.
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

package sun.nio.ch;

import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.channels.*;


class Net {                                             // package-private

    private Net() { }


    // -- Miscellaneous utilities --

    static InetSocketAddress checkAddress(SocketAddress sa) {
        if (sa == null)
            throw new IllegalArgumentException();
        if (!(sa instanceof InetSocketAddress))
            throw new UnsupportedAddressTypeException(); // ## needs arg
        InetSocketAddress isa = (InetSocketAddress)sa;
        if (isa.isUnresolved())
            throw new UnresolvedAddressException(); // ## needs arg
        InetAddress addr = isa.getAddress();
        if (!(addr instanceof Inet4Address || addr instanceof Inet6Address))
            throw new IllegalArgumentException("Invalid address type");
        return isa;
    }

    static InetSocketAddress asInetSocketAddress(SocketAddress sa) {
        if (!(sa instanceof InetSocketAddress))
            throw new UnsupportedAddressTypeException();
        return (InetSocketAddress)sa;
    }

    static void translateToSocketException(Exception x)
        throws SocketException
    {
        if (x instanceof SocketException)
            throw (SocketException)x;
        Exception nx = x;
        if (x instanceof ClosedChannelException)
            nx = new SocketException("Socket is closed");
        else if (x instanceof AlreadyBoundException)
            nx = new SocketException("Already bound");
        else if (x instanceof NotYetBoundException)
            nx = new SocketException("Socket is not bound yet");
        else if (x instanceof UnsupportedAddressTypeException)
            nx = new SocketException("Unsupported address type");
        else if (x instanceof UnresolvedAddressException) {
            nx = new SocketException("Unresolved address");
        }
        if (nx != x)
            nx.initCause(x);

        if (nx instanceof SocketException)
            throw (SocketException)nx;
        else if (nx instanceof RuntimeException)
            throw (RuntimeException)nx;
        else
            throw new Error("Untranslated exception", nx);
    }

    static void translateException(Exception x,
                                   boolean unknownHostForUnresolved)
        throws IOException
    {
        if (x instanceof IOException)
            throw (IOException)x;
        // Throw UnknownHostException from here since it cannot
        // be thrown as a SocketException
        if (unknownHostForUnresolved &&
            (x instanceof UnresolvedAddressException))
        {
             throw new UnknownHostException();
        }
        translateToSocketException(x);
    }

    static void translateException(Exception x)
        throws IOException
    {
        translateException(x, false);
    }


    // -- Socket operations --

    static FileDescriptor socket(boolean stream) throws IOException {
        return IOUtil.newFD(socket0(stream, false));
    }

    static FileDescriptor serverSocket(boolean stream) {
        return IOUtil.newFD(socket0(stream, true));
    }

    // Due to oddities SO_REUSEADDR on windows reuse is ignored
    private static native int socket0(boolean stream, boolean reuse);

    static native void bind(FileDescriptor fd, InetAddress addr, int port)
        throws IOException;

    static native int connect(FileDescriptor fd,
                              InetAddress remote,
                              int remotePort,
                              int trafficClass)
        throws IOException;


    private static native int localPort(FileDescriptor fd)
        throws IOException;

    private static native InetAddress localInetAddress(FileDescriptor fd)
        throws IOException;

    static InetSocketAddress localAddress(FileDescriptor fd) {
        try {
            return new InetSocketAddress(localInetAddress(fd),
                                         localPort(fd));
        } catch (IOException x) {
            throw new Error(x);         // Can't happen
        }
    }

    static int localPortNumber(FileDescriptor fd) {
        try {
            return localPort(fd);
        } catch (IOException x) {
            throw new Error(x);         // Can't happen
        }
    }

    /**
     * jnode: OpenJDK 7's "unspecified protocol family" marker, added because the
     * 7-level socket-option call sites pass it. Verbatim from ../openjdk7.
     */
    static final ProtocolFamily UNSPEC = new ProtocolFamily() {
        public String name() { return "UNSPEC"; }
    };

    private static native int getIntOption0(FileDescriptor fd, int opt)
        throws IOException;

    static int getIntOption(FileDescriptor fd, int opt)
        throws IOException
    {
        return getIntOption0(fd, opt);
    }


    private static native void setIntOption0(FileDescriptor fd,
                                             int opt, int arg)
        throws IOException;

    static void setIntOption(FileDescriptor fd, int opt, int arg)
        throws IOException
    {
        setIntOption0(fd, opt, arg);
    }

    private static native void initIDs();

    static {
        Util.load();
        initIDs();
    }


    /* ---- OpenJDK 7 socket-option API (sun.nio.ch.Net) -------------------
       jnode: 7's Net.setSocketOption/getSocketOption route through the
       SocketOptionRegistry/OptionKey pair and the parameterised int-option
       natives getIntOption0(fd, mayNeedConversion, level, name, arg) /
       setIntOption0(...), none of which this JNode port has. JNode already has
       its own option layer - the 6-era getIntOption/setIntOption natives keyed
       by a java.net.SocketOptions int constant, with the name-to-constant
       mapping that SocketOptsImpl.IP.TCP and DatagramSocketAdaptor already
       carry. So the 7 API is bridged onto the JNode layer: the standard option
       names are mapped to their java.net.SocketOptions constants and forwarded
       to the existing natives. Options outside that table are rejected, which
       is consistent: JNode's supportedOptions() never offers them. */

    static void setSocketOption(FileDescriptor fd, ProtocolFamily family,
                                SocketOption<?> name, Object value)
        throws IOException
    {
        if (value == null)
            throw new IllegalArgumentException("Invalid option value");

        // only simple values supported by this method
        Class<?> type = name.type();
        if (type != Integer.class && type != Boolean.class)
            throw new UnsupportedOperationException("'" + name + "' not supported");

        int opt = jnodeSocketOptionConstant(name);
        int arg;
        if (type == Integer.class) {
            arg = ((Integer)value).intValue();
        } else {
            arg = ((Boolean)value).booleanValue() ? 1 : 0;
        }
        setIntOption(fd, opt, arg);
    }

    static Object getSocketOption(FileDescriptor fd, ProtocolFamily family,
                                  SocketOption<?> name)
        throws IOException
    {
        Class<?> type = name.type();
        if (type != Integer.class && type != Boolean.class)
            throw new UnsupportedOperationException("'" + name + "' not supported");

        int value = getIntOption(fd, jnodeSocketOptionConstant(name));
        if (type == Integer.class) {
            return Integer.valueOf(value);
        }
        return Boolean.valueOf(value != 0);
    }

    /**
     * jnode: the name-to-constant bridge, see the note on setSocketOption.
     * The constants are java.net.SocketOptions, which is exactly what the
     * JNode getIntOption/setIntOption natives are keyed by.
     */
    private static int jnodeSocketOptionConstant(SocketOption<?> name) {
        if (name == StandardSocketOptions.SO_RCVBUF)      return SocketOptions.SO_RCVBUF;
        if (name == StandardSocketOptions.SO_SNDBUF)      return SocketOptions.SO_SNDBUF;
        if (name == StandardSocketOptions.SO_REUSEADDR)   return SocketOptions.SO_REUSEADDR;
        if (name == StandardSocketOptions.SO_KEEPALIVE)   return SocketOptions.SO_KEEPALIVE;
        if (name == StandardSocketOptions.SO_LINGER)      return SocketOptions.SO_LINGER;
        if (name == StandardSocketOptions.SO_BROADCAST)   return SocketOptions.SO_BROADCAST;
        if (name == StandardSocketOptions.SO_OOBINLINE)   return java.net.SocketOptions.SO_OOBINLINE;
        if (name == StandardSocketOptions.TCP_NODELAY)    return SocketOptions.TCP_NODELAY;
        if (name == StandardSocketOptions.IP_TOS)         return SocketOptions.IP_TOS;
        throw new UnsupportedOperationException("'" + name + "' not supported");
    }
}
