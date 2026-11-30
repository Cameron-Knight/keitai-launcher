package com.keitai.launcher;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.TextView;

/** Shared keitai chrome: pictogram bar, gradient title bar, 3-slot soft-key bar, instant transitions. */
abstract class KeitaiActivity extends Activity {
    protected Palette pal;
    private int palIndex;
    protected float dp;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        dp = getResources().getDisplayMetrics().density;
        palIndex = Palette.index(this);
        pal = Palette.ALL[palIndex];
    }

    @Override protected void onResume() {
        super.onResume();
        if (Palette.index(this) != palIndex) { recreate(); return; }
        hideStatusBar();
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideStatusBar();
    }

    /** We draw our own pictogram row, so hide Android's (swipe down still reveals it). */
    private void hideStatusBar() {
        WindowInsetsController c = getWindow().getInsetsController();
        if (c == null) return;
        c.hide(WindowInsets.Type.statusBars());
        c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }

    /** Colours the standard pieces. title == null means standby screen (no title bar). */
    protected void applyChrome(String title, boolean standby) {
        View root = findViewById(R.id.root);
        if (root != null && !standby) root.setBackgroundColor(pal.screenBg);

        PictoBarView picto = findViewById(R.id.picto);
        if (picto != null) picto.setColors(standby ? pal.pictoStandby : pal.pictoMenu, standby ? 0 : pal.softBar);

        TextView header = findViewById(R.id.header);
        if (header != null) {
            header.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{pal.headerTop, pal.headerBottom}));
            header.setTextColor(pal.headerText);
            header.setShadowLayer(2 * dp, 0, dp, 0x66000000);
            if (title != null) header.setText(title);
        }

        View bar = findViewById(R.id.soft_bar);
        if (bar != null) bar.setBackgroundColor(standby ? 0x66000000 : pal.softBar);
        int[] ids = {R.id.soft_left, R.id.soft_center, R.id.soft_right};
        for (int i = 0; i < 3; i++) {
            TextView t = findViewById(ids[i]);
            if (t == null) continue;
            GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{lift(pal.softKey), pal.softKey});
            g.setCornerRadius(5 * dp);
            t.setBackground(g);
            t.setTextColor(pal.softText);
            final int slot = i;
            t.setOnClickListener(v -> { if (slot == 0) onSoftLeft(); else if (slot == 1) onSoftCenter(); else onSoftRight(); });
        }
    }

    protected void setSoftKeys(String left, String center, String right) {
        setSoft(R.id.soft_left, left);
        setSoft(R.id.soft_center, center);
        setSoft(R.id.soft_right, right);
    }

    private void setSoft(int id, String s) {
        TextView t = findViewById(id);
        if (t == null) return;
        t.setText(s);
        t.setVisibility(s == null || s.isEmpty() ? View.INVISIBLE : View.VISIBLE);
    }

    private static int lift(int c) {
        int r = (c >> 16) & 0xFF, g = (c >> 8) & 0xFF, b = c & 0xFF;
        r = Math.min(255, r + 40); g = Math.min(255, g + 40); b = Math.min(255, b + 40);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /** Orange-edged selection cursor, like the docomo menu highlight. */
    protected Drawable cursorDrawable() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(pal.cursor);
        g.setStroke((int) (2 * dp), pal.cursorEdge);
        g.setCornerRadius(7 * dp);
        return g;
    }

    /** Grid position for a keypad key: 1–9 → 0–8, * → 9, 0 → 10, # → 11. -1 otherwise. */
    protected static int gridIndexForKey(int code) {
        if (code >= KeyEvent.KEYCODE_1 && code <= KeyEvent.KEYCODE_9) return code - KeyEvent.KEYCODE_1;
        if (code == KeyEvent.KEYCODE_STAR) return 9;
        if (code == KeyEvent.KEYCODE_0) return 10;
        if (code == KeyEvent.KEYCODE_POUND) return 11;
        return -1;
    }

    protected void onSoftLeft() {}
    protected void onSoftCenter() {}
    protected void onSoftRight() { finish(); }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            KeyLog.lastKeyCode = e.getKeyCode();
            KeyLog.lastScanCode = e.getScanCode();
            if (e.getRepeatCount() == 0) {
                if (e.getKeyCode() == KeyEvent.KEYCODE_SOFT_LEFT) { onSoftLeft(); return true; }
                if (e.getKeyCode() == KeyEvent.KEYCODE_SOFT_RIGHT) { onSoftRight(); return true; }
            }
        }
        return super.dispatchKeyEvent(e);
    }

    @Override public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
