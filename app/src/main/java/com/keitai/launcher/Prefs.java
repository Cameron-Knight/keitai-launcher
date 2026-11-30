package com.keitai.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.display.DisplayManager;

final class Prefs {
    private Prefs() {}

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("keitai", Context.MODE_PRIVATE);
    }

    /** 0 = Silver White, 1 = Navy Blue, 2 = Turquoise. */
    static int theme(Context c) { return p(c).getInt("theme", 1); }

    static void setTheme(Context c, int t) { p(c).edit().putInt("theme", t).apply(); }

    /**
     * Lock-screen idle clock. Defaults ON for phones without an outer screen (Pixel),
     * OFF for flip phones that have one (S22), until the user picks.
     */
    static boolean idleEnabled(Context c) {
        SharedPreferences s = p(c);
        if (s.contains("idle")) return s.getBoolean("idle", false);
        DisplayManager dm = c.getSystemService(DisplayManager.class);
        return dm == null || MainActivity.findOuter(dm) == null;
    }

    static void setIdle(Context c, boolean on) { p(c).edit().putBoolean("idle", on).apply(); }
}
