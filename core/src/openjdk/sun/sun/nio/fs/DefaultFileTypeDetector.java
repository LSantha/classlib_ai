/*
 * Copyright (c) 2008, 2009, Oracle and/or its affiliates. All rights reserved.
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

package sun.nio.fs;

import java.nio.file.spi.FileTypeDetector;

public class DefaultFileTypeDetector {
    private DefaultFileTypeDetector() { }

    public static FileTypeDetector create() {
        /*jnode: the solaris implementation delegates to GnomeFileTypeDetector,
                  which needs UnixPath - and UnixPath is the generated-table class
                  this tree does not carry (the same class of build-generated
                  carrier as the sun.nio.cs tables). JNode also has no Gnome/XDG
                  mime infrastructure, so the file-type detector is a no-op:
                  probeContentType then falls back to the default
                  implementation, which is what a platform without mime support
                  does. The honest state is API-complete, provider deferred. */
        return new FileTypeDetector() {
            public String probeContentType(java.nio.file.Path path)
                throws java.io.IOException {
                throw new java.io.IOException("Content type detection not " +
                    "supported on this platform");
            }
        };
    }
}
