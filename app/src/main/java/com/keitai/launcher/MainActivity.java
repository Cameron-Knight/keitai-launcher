package com.keitai.launcher;

import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.view.Display;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextClock;
import android.widget.TextView;

/** Standby screen (待受画面). Inner UI in English; outer screen in Japanese. */
public class MainActivity extends KeitaiActivity {
    private DisplayManager dm;
    private OuterPresentation outer;

    private final DisplayManager.DisplayListener displayListener = new DisplayManager.DisplayListener() {
        @Override public void onDisplayAdded(int id) { updateOuter(); }
        @Override public void onDisplayRemoved(int id) { updateOuter(); }
        @Override public void onDisplayChanged(int id) {}
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        ((StandbyBackgroundView) findViewById(R.id.bg)).setPalette(pal);

        int fg = pal.pictoStandby;
        int shadow = (fg & 0xFFFFFF) > 0x808080 ? 0x99000000 : 0x66FFFFFF;
        for (int id : new int[]{R.id.date, R.id.clock, R.id.notice}) {
            TextView t = findViewById(id);
            t.setTextColor(fg);
            t.setShadowLayer(3 * dp, 0, dp, shadow);
        }

        applyChrome(null, true);
        setSoftKeys("Mail", "MENU", "Contacts");

        dm = getSystemService(DisplayManager.class);
        dm.registerDisplayListener(displayListener, null);
        updateOuter();
    }

    @Override protected void onResume() {
        super.onResume();
        TextView notice = findViewById(R.id.notice);
        notice.setText("Mobile Light ON");
        notice.setVisibility(Torch.on ? View.VISIBLE : View.GONE);
        updateOuter();
    }

    @Override protected void onDestroy() {
        dm.unregisterDisplayListener(displayListener);
        if (outer != null) outer.dismiss();
        super.onDestroy();
    }

    /** Prefer a display Android marks as a presentation target, else any non-built-in one. */
    static Display findOuter(DisplayManager dm) {
        Display[] pres = dm.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION);
        if (pres.length > 0) return pres[0];
        for (Display d : dm.getDisplays()) {
            if (d.getDisplayId() != Display.DEFAULT_DISPLAY) return d;
        }
        return null;
    }

    private void updateOuter() {
        if (isFinishing() || isDestroyed()) return;
        Display d = findOuter(dm);
        if (outer != null && (d == null || outer.getDisplay().getDisplayId() != d.getDisplayId())) {
            outer.dismiss();
            outer = null;
        }
        if (d != null && outer == null) {
            outer = new OuterPresentation(this, d);
            try {
                outer.show();
            } catch (WindowManager.InvalidDisplayException e) {
                outer = null;
            }
        }
    }

    private void openMenu() {
        startActivity(new android.content.Intent(this, MenuActivity.class));
        overridePendingTransition(0, 0);
    }

    @Override protected void onSoftLeft() { Actions.run(this, "mail"); }
    @Override protected void onSoftCenter() { openMenu(); }
    @Override protected void onSoftRight() { Actions.run(this, "contacts"); }

    @Override public void onBackPressed() { /* home screen: nowhere to go back to */ }

    @Override public boolean onKeyDown(int code, KeyEvent e) {
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_MENU:       openMenu(); return true;
            case KeyEvent.KEYCODE_DPAD_UP:    Actions.run(this, "mail"); return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:  Actions.run(this, "contacts"); return true;
            case KeyEvent.KEYCODE_DPAD_LEFT:  Actions.run(this, "calllog"); return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT: Actions.run(this, "camera"); return true;
            case KeyEvent.KEYCODE_CALL:       Actions.run(this, "calllog"); return true;
            case KeyEvent.KEYCODE_STAR:       Actions.dial(this, "*"); return true;
            case KeyEvent.KEYCODE_POUND:      Actions.dial(this, "#"); return true;
        }
        if (code >= KeyEvent.KEYCODE_0 && code <= KeyEvent.KEYCODE_9) {
            Actions.dial(this, String.valueOf(code - KeyEvent.KEYCODE_0));
            return true;
        }
        return super.onKeyDown(code, e);
    }
}
