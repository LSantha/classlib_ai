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

import java.nio.channels.spi.SelectorProvider;

/**
 * JNode variant of the platform selector provider factory.
 * <p>
 * The OpenJDK platform versions return the epoll/poll/devpoll providers, whose
 * natives are not implemented by the JNode VM. The working selector stack on
 * JNode is the GNU Classpath one (gnu.java.nio.SelectorImpl on top of the
 * JNode VMSelector), so this variant returns that provider instead.
 */
public class DefaultSelectorProvider {

    /**
     * Prevent instantiation.
     */
    private DefaultSelectorProvider() {
    }

    /**
     * Returns the default SelectorProvider.
     *
     * @return the GNU Classpath selector provider
     */
    public static SelectorProvider create() {
        return new gnu.java.nio.SelectorProviderImpl();
    }
}
