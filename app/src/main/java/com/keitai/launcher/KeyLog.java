package com.keitai.launcher;

/** Remembers the last hardware key so Diagnostics can show what the S22 actually sends. */
final class KeyLog {
    private KeyLog() {}
    static volatile int lastKeyCode = -1;
    static volatile int lastScanCode = -1;
}
