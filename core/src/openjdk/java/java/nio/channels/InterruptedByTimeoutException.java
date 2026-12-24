/*
 * Copyright (c) 2007, 2009, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 */

package java.nio.channels;

import java.io.IOException;

/**
 * Unchecked exception thrown when a blocking operation times out.
 *
 * @since 1.7
 */
public class InterruptedByTimeoutException
    extends IOException
{
    private static final long serialVersionUID = -4267334516840286543L;

    /**
     * Constructs an instance of this class.
     */
    public InterruptedByTimeoutException() { }
}
