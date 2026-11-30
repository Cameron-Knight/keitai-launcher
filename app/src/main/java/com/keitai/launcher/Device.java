package com.keitai.launcher;

import android.content.Context;
import android.content.res.Configuration;

/** Tells keypad flip phones (CAT S22) apart from touch-only phones (Pixel). */
final class Device {
    private Device() {}

    static boolean hasKeypad(Context c) {
        Configuration cfg = c.getResources().getConfiguration();
        return cfg.keyboard == Configuration.KEYBOARD_12KEY || cfg.navigation == Configuration.NAVIGATION_DPAD;
    }

    /** Tall modern screen (Pixel 8 ≈ 914dp) vs. 4:3 flip screen (S22 ≈ 427dp). */
    static boolean isTall(Context c) {
        return c.getResources().getConfiguration().screenHeightDp > 640;
    }
}
