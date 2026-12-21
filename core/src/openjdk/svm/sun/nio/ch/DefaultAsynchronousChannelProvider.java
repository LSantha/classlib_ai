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

import java.nio.channels.spi.AsynchronousChannelProvider;

/**
 * JNode variant of the platform asynchronous channel provider factory.
 * <p>
 * The OpenJDK platform versions return completion-port based providers that
 * the JNode VM does not implement. Asynchronous channels are not supported on
 * JNode, so creating the provider fails with a clear message.
 */
public class DefaultAsynchronousChannelProvider {

    /**
     * Prevent instantiation.
     */
    private DefaultAsynchronousChannelProvider() {
    }

    /**
     * Returns the default AsynchronousChannelProvider.
     *
     * @return never returns
     */
    public static AsynchronousChannelProvider create() {
        throw new UnsupportedOperationException(
            "Asynchronous channels are not supported on JNode");
    }
}
