/*
 * jnode: this file is NOT in either OpenJDK tree. 7 split the old
 * sun.font.FontManager monolith into an interface (sun/font/FontManager.java in
 * 7's share tree) plus an implementation class sun/font/SunFontManager.java,
 * and the 7-level callers in this tree
 * (sun/font/{CompositeFont,FileFont,FontUtilities,FontDesignMetrics,
 *   TrueTypeFont,TrueTypeGlyphMapper} and sun/awt/PlatformFont)
 * are already at that 7 shape - they call SunFontManager.getInstance(),
 * fm.addToPool(...), fm.getEUDCFont(), sfm.tmpFontFiles, ...
 *
 * JNode never took that split: our sun/font/FontManager.java is still the 6-era
 * monolith, a JNode port whose members are static. So this class is a JNode
 * adapter that bridges the two shapes:
 *
 *   - it extends FontManager, so "fm instanceof SunFontManager" and a
 *     SunFontManager-typed parameter (CompositeFont's 7 constructor) work;
 *   - it is a singleton, matching 7's getInstance();
 *   - every instance method delegates to the corresponding static in the JNode
 *     FontManager port, so all existing behaviour - the channel pool, the EUDC
 *     font, deferred-font loading, bad-font deregistration - is unchanged;
 *   - the one member with no JNode counterpart is tmpFontFiles: 7 tracks the
 *     temporary files it creates when loading a font from an input stream.
 *     JNode loads fonts from the filesystem and never creates such temporaries,
 *     so the collection is kept empty and FileFont's
 *     tmpFontFiles.remove(fontFile) is a no-op, documented rather than
 *     silently absent.
 *
 * It lives next to the port it adapts (same package, same source directory as
 * the JNode FontManager.java) so the pair reads as one unit.
 */

package sun.font;

import javax.swing.plaf.FontUIResource;
import java.io.File;
import java.util.Vector;

public class SunFontManager extends FontManager {

    private static final SunFontManager instance = new SunFontManager();

    private SunFontManager() {
    }

    /**
     * jnode: 7's accessor. Returns the singleton the rest of the classlib uses.
     */
    public static SunFontManager getInstance() {
        return instance;
    }

    /* ---- 7's SunFontManager surface, delegating to the JNode FontManager port ---- */

    public static void addToPool(FileFont font) {
        FontManager.addToPool(font);
    }

    public Font2D getEUDCFont() {
        return eudcFont;
    }

    public static void deRegisterBadFont(Font2D font2D) {
        FontManager.deRegisterBadFont(font2D);
    }

    public static PhysicalFont initialiseDeferredFont(String fileNameKey) {
        return FontManager.initialiseDeferredFont(fileNameKey);
    }

    public static PhysicalFont getDefaultPhysicalFont() {
        return FontManager.getDefaultPhysicalFont();
    }

    public static Font2D findFont2D(String name, int style, int fallback) {
        return FontManager.findFont2D(name, style, fallback);
    }

    public static FontUIResource getFontConfigFUIR(String fcFamily, int style, int size) {
        return FontManager.getFontConfigFUIR(fcFamily, style, size);
    }

    /**
     * jnode: see the note above - JNode never creates temporary font files, so
     * this is always empty and the removals are no-ops.
     */
    public Vector<File> tmpFontFiles = new Vector<File>();
}