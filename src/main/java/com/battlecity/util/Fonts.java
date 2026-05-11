package com.battlecity.util;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Set;

public final class Fonts {
    private Fonts() {}

    // Monospaced fonts that support Cyrillic, in priority order
    private static final String[] CYRILLIC_FONTS = {
        "Courier New", "DejaVu Sans Mono", "Liberation Mono",
        "Lucida Console", "Consolas", "Monospaced"
    };

    private static final String CHOSEN;

    static {
        Set<String> available = Set.of(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
        );
        String found = "Monospaced";
        for (String name : CYRILLIC_FONTS) {
            if (available.contains(name)) { found = name; break; }
        }
        CHOSEN = found;
    }

    public static Font bold(int size)  { return new Font(CHOSEN, Font.BOLD,  size); }
    public static Font plain(int size) { return new Font(CHOSEN, Font.PLAIN, size); }
}
