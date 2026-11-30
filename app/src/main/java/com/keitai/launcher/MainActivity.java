package com.keitai.launcher;

import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.MotionEvent;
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
    private boolean keypad;
    private GestureDetector swipe;

    private final DisplayManager.DisplayListener displayListener = new DisplayManager.DisplayListener() {
        @Override public void onDisplayAdded(int id) { updateOuter(); }
        @Override public void onDisplayRemoved(int id) { updateOuter(); }
        @Override public void onDisplayChanged(int id) { scheduleOuterCheck(300); }
    };

    /**
     * Presentation cancels itself whenever its display changes (brightness, power state,
     * metrics), and CAT's firmware then takes the outer screen back. This watchdog notices
     * and puts the Japanese screen back. It keeps running while other apps are open.
     */
    private final Runnable outerWatchdog = new Runnable() {
        @Override public void run() {
            updateOuter();
            getWindow().getDecorView().removeCallbacks(this);
            getWindow().getDecorView().postDelayed(this, 3_000);
        }
    };

    private final Runnable outerCheck = this::updateOuter;

    private void scheduleOuterCheck(long delayMs) {
        View v = getWindow().getDecorView();
        v.removeCallbacks(outerCheck);
        v.postDelayed(outerCheck, delayMs);
    }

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
        keypad = Device.hasKeypad(this);
        // Flip phone: keypad dials directly. Touch phone: right soft key opens the dialer.
        setSoftKeys("Mail", "MENU", keypad ? "Contacts" : "Dial");

        if (Device.isTall(this)) {
            TextClock date = findViewById(R.id.date);
            TextClock clock = findViewById(R.id.clock);
            date.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
            clock.setTextSize(TypedValue.COMPLEX_UNIT_SP, 108);
            ((android.widget.LinearLayout.LayoutParams) date.getLayoutParams()).topMargin = (int) (90 * dp);
        }

        swipe = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (vy < -900 && Math.abs(vy) > Math.abs(vx)) { openMenu(); return true; }
                return false;
            }
        });

        dm = getSystemService(DisplayManager.class);
        dm.registerDisplayListener(displayListener, null);
        updateOuter();
        getWindow().getDecorView().postDelayed(outerWatchdog, 3_000);
    }

    @Override protected void onResume() {
        super.onResume();
        TextView notice = findViewById(R.id.notice);
        notice.setText("Mobile Light ON");
        notice.setVisibility(Torch.on ? View.VISIBLE : View.GONE);
        updateOuter();
    }

    @Override protected void onDestroy() {
        View v = getWindow().getDecorView();
        v.removeCallbacks(outerWatchdog);
        v.removeCallbacks(outerCheck);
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
        if (outer != null && !outer.isShowing()) outer = null;   // cancelled by the system
        if (outer != null && (d == null || outer.getDisplay().getDisplayId() != d.getDisplayId())) {
            outer.dismiss();
            outer = null;
        }
        if (d != null && outer == null) {
            final OuterPresentation p = new OuterPresentation(this, d);
            p.setOnDismissListener(di -> {
                if (outer == p) outer = null;
                scheduleOuterCheck(500);
            });
            outer = p;
            try {
                p.show();
            } catch (WindowManager.InvalidDisplayException | WindowManager.BadTokenException e) {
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
    @Override protected void onSoftRight() { Actions.run(this, keypad ? "contacts" : "dial"); }

    /** Swipe up anywhere on standby opens the menu (touch phones). */
    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        if (swipe != null && swipe.onTouchEvent(e)) return true;
        return super.dispatchTouchEvent(e);
    }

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
