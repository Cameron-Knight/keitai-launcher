package com.keitai.launcher;

import android.content.Context;
import android.content.SharedPreferences;

final class Prefs {
    private Prefs() {}

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("keitai", Context.MODE_PRIVATE);
    }

    /** 0 = Silver White, 1 = Navy Blue, 2 = Turquoise. */
    static int theme(Context c) { return p(c).getInt("theme", 1); }

    static void setTheme(Context c, int t) { p(c).edit().putInt("theme", t).apply(); }
}
