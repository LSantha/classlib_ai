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

package jdk.internal.ref;

/**
 * Compatibility shim for OpenJDK 9 code that uses
 * {@code jdk.internal.ref.CleanerFactory}.  JNode's class library predates
 * {@code java.lang.ref.Cleaner}; registrations are mapped onto
 * {@link sun.misc.Cleaner}.
 */
public final class CleanerFactory {

    private static final Cleaner CLEANER = new Cleaner();

    private CleanerFactory() {
    }

    public static Cleaner cleaner() {
        return CLEANER;
    }

    public static final class Cleaner {
        private Cleaner() {
        }

        public Object register(Object obj, Runnable action) {
            return sun.misc.Cleaner.create(obj, action);
        }
    }
}
