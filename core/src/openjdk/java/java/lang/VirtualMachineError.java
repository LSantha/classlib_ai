/*
 * Copyright (c) 1995, 1997, Oracle and/or its affiliates. All rights reserved.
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

package java.lang;

/**
 * Thrown to indicate that the Java Virtual Machine is broken or has 
 * run out of resources necessary for it to continue operating. 
 *
 *
 * @author  Frank Yellin
 * @since   JDK1.0
 */
abstract public
class VirtualMachineError extends Error {
    // @vm-specific JDK 8 API alignment: the (String, Throwable) and (Throwable)
    // constructors are part of both the JDK 7 and JDK 8 spec (they exist since 1.4)
    // but are absent from this b147 file; the openjdk8 tree needs them.
    /**
     * Constructs a <code>VirtualMachineError</code> with no detail message.
     */
    public VirtualMachineError() {
	super();
    }

    /**
     * Constructs a <code>VirtualMachineError</code> with the specified
     * detail message and cause.
     *
     * @param s     the detail message
     * @param cause the cause, or null if the cause is nonexistent or unknown
     * @since 1.4
     */
    public VirtualMachineError(String s, Throwable cause) {
	super(s, cause);
    }

    /**
     * Constructs a <code>VirtualMachineError</code> with the specified
     * cause and a detail message of <code>(cause==null ? null : cause.toString())</code>.
     *
     * @param cause the cause, or null if the cause is nonexistent or unknown
     * @since 1.4
     */
    public VirtualMachineError(Throwable cause) {
	super(cause);
    }

    /**
     * Constructs a <code>VirtualMachineError</code> with the specified 
     * detail message. 
     *
     * @param   s   the detail message.
     */
    public VirtualMachineError(String s) {
	super(s);
    }
}
