/*
 * $Id$
 *
 * Copyright (C) 2003-2015 JNode.org
 *
 * This library is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation; either version 2.1 of the License, or
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this library; If not, write to the Free Software Foundation,
 * Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1301 USA.
 */

package sun.font;

import sun.awt.FontConfiguration;
import sun.awt.JNodeFontConfiguration;

/**
 * JNode's concrete SunFontManager.
 *
 * There is no fontconfig, no X11/Win32/macOS font backend and no
 * platform font directory in JNode: the shipped faces are registered
 * with the FontManager registries at startup by the OS-side
 * FontManagerImpl (registerShippedFonts), so the platform hooks here
 * only have to answer the "there is nothing on disk" cases.
 */
public final class JNodeFontManager extends SunFontManager {

    public JNodeFontManager() {
        // The OS layer (sun.font.FontManagerImpl in jnode_ai) knows
        // where the shipped faces live and how to load them; ask it
        // to register them into this instance's registries. Done
        // here, after super(), because the registries are
        // per-instance and the factory has not published the
        // singleton yet while the class is being initialised.
        // Reflective: the classlib builds without the OS layer.
        try {
            Class<?> impl = Class.forName("sun.font.FontManagerImpl");
            java.lang.reflect.Method m = impl.getDeclaredMethod(
                "registerShippedFonts", SunFontManager.class);
            m.setAccessible(true);
            m.invoke(null, this);
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected String getFontPath(boolean noType1Fonts) {
        return "";
    }

    @Override
    public String[] getDefaultPlatformFont() {
        return new String[] { "DejaVu Sans", "DejaVuSans.ttf" };
    }

    @Override
    protected FontConfiguration createFontConfiguration() {
        return new JNodeFontConfiguration(this);
    }

    @Override
    public FontConfiguration createFontConfiguration(boolean preferLocaleFonts,
                                                     boolean preferPropFonts) {
        return new JNodeFontConfiguration(this, preferLocaleFonts,
                                          preferPropFonts);
    }
}
