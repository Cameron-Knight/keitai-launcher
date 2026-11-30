package com.keitai.launcher;

import android.content.Context;

/** Colour sets modelled on the three docomo flip colourways (white, navy, turquoise). */
final class Palette {
    final String name;
    final int bgTop, bgBottom, wave;          // standby wallpaper
    final int headerTop, headerBottom, headerText;
    final int screenBg, text, subText;        // menu / list screens
    final int cursor, cursorEdge;             // selection highlight
    final int softBar, softKey, softText;     // bottom soft-key bar
    final int pictoStandby, pictoMenu;        // status pictograms

    private Palette(String name, int bgTop, int bgBottom, int wave,
                    int headerTop, int headerBottom, int headerText,
                    int screenBg, int text, int subText,
                    int cursor, int cursorEdge,
                    int softBar, int softKey, int softText,
                    int pictoStandby, int pictoMenu) {
        this.name = name; this.bgTop = bgTop; this.bgBottom = bgBottom; this.wave = wave;
        this.headerTop = headerTop; this.headerBottom = headerBottom; this.headerText = headerText;
        this.screenBg = screenBg; this.text = text; this.subText = subText;
        this.cursor = cursor; this.cursorEdge = cursorEdge;
        this.softBar = softBar; this.softKey = softKey; this.softText = softText;
        this.pictoStandby = pictoStandby; this.pictoMenu = pictoMenu;
    }

    static final Palette[] ALL = {
        new Palette("Silver White",
            0xFFF6F6F4, 0xFFD3D5D9, 0xFF9AA0AA,
            0xFFB4BAC4, 0xFF737B88, 0xFFFFFFFF,
            0xFFF2F2F0, 0xFF26292E, 0xFF5B616B,
            0x55FF9F1C, 0xFFFF8A00,
            0xFF3A3F47, 0xFF5A616C, 0xFFFFFFFF,
            0xFF33373D, 0xFFFFFFFF),
        new Palette("Navy Blue",
            0xFF0D2244, 0xFF040A16, 0xFF2F6FD6,
            0xFF2A5AA8, 0xFF0E2347, 0xFFFFFFFF,
            0xFF07142A, 0xFFFFFFFF, 0xFFA9C1E8,
            0x664C9BFF, 0xFF8CC4FF,
            0xFF000000, 0xFF1C3560, 0xFFFFFFFF,
            0xFFFFFFFF, 0xFFFFFFFF),
        new Palette("Turquoise",
            0xFFEAFBF8, 0xFF8EDDD3, 0xFF14A898,
            0xFF2CC2B1, 0xFF0B7A6E, 0xFFFFFFFF,
            0xFFF0FBF9, 0xFF0F2E2B, 0xFF3D6B66,
            0x55FFC21C, 0xFFFF9F00,
            0xFF0B5E55, 0xFF13897C, 0xFFFFFFFF,
            0xFF0F2E2B, 0xFFFFFFFF),
    };

    static int index(Context c) { return ((Prefs.theme(c) % ALL.length) + ALL.length) % ALL.length; }

    static Palette get(Context c) { return ALL[index(c)]; }
}
