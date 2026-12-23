/*
 * Copyright (c) 2003-2026, JNode.org
 *
 * This library is free software; you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation; either version 2.1 of the License, or
 * (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU Lesser General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this library; If not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA.
 */

package com.sun.tools.apt;

import com.sun.mirror.apt.AnnotationProcessorFactory;

/**
 * @vm-specific JNode shim for the {@code com.sun.tools.apt.Main} entry point.
 * <p>
 * The standalone APT tool was removed from OpenJDK 8 (annotation processing
 * lives in javac), but the JAX-WS {@code wsgen} tool still has an APT entry
 * path that references this class. Only the signature is provided so the
 * jaxws tree keeps compiling; invoking it fails with a clear message instead
 * of a {@link NoClassDefFoundError}. Use {@code javac -processor} instead.
 */
public final class Main {

    private Main() {
    }

    /**
     * Entry point compatible with the removed APT tool.
     *
     * @param factory the annotation processor factory
     * @param args    the command line arguments
     * @return never returns
     * @throws UnsupportedOperationException always, APT is not available on
     *         Java 8
     */
    public static int process(AnnotationProcessorFactory factory, String[] args) {
        throw new UnsupportedOperationException(
            "apt is not available on Java 8; use javac annotation processing");
    }
}
