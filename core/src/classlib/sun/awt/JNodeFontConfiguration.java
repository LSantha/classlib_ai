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

package sun.awt;

import java.nio.charset.Charset;
import java.util.HashMap;

import sun.font.CompositeFontDescriptor;
import sun.font.SunFontManager;

/**
 * JNode's FontConfiguration. There is no fontconfig file and no
 * platform font directory: the logical families are wired to the
 * shipped faces directly by the OS-side FontManagerImpl, so all the
 * fontconfig-derived tables stay empty and every accessor that would
 * read them returns an empty result.
 */
public final class JNodeFontConfiguration extends FontConfiguration {

    public JNodeFontConfiguration(SunFontManager fm) {
        super(fm);
        setFontConfiguration();
    }

    public JNodeFontConfiguration(SunFontManager fm,
                                  boolean preferLocaleFonts,
                                  boolean preferPropFonts) {
        super(fm);
        setFontConfiguration();
        this.preferLocaleFonts = preferLocaleFonts;
        this.preferPropFonts = preferPropFonts;
    }

    @Override
    public synchronized boolean init() {
        return true;
    }

    @Override
    public String getExtraFontPath() {
        return null;
    }

    @Override
    public String getVersion() {
        return "1";
    }

    @Override
    public int getNumberCoreFonts() {
        return 0;
    }

    @Override
    public String[] getPlatformFontNames() {
        return new String[0];
    }

    @Override
    public CompositeFontDescriptor[] get2DCompositeFontInfo() {
        return new CompositeFontDescriptor[0];
    }

    @Override
    public String getFallbackFamilyName(String fontName,
                                        String defaultFallback) {
        String name = getCompatibilityFamilyName(fontName);
        if (name != null) {
            return name;
        }
        return defaultFallback;
    }

    @Override
    protected void initReorderMap() {
        reorderMap = new HashMap();
    }

    @Override
    protected String getEncoding(String awtFontName,
                                 String characterSubsetName) {
        return null;
    }

    @Override
    protected Charset getDefaultFontCharset(String fontName) {
        return Charset.defaultCharset();
    }

    @Override
    protected String getFaceNameFromComponentFontName(String componentFontName) {
        return componentFontName;
    }

    @Override
    protected String getFileNameFromComponentFontName(String componentFontName) {
        return null;
    }
}
