package com.keitai.launcher;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Locale;
import java.util.Random;

/**
 * Japanese keitai idle screen shown over the lock screen (phones without an outer screen).
 * It never unlocks anything itself: a tap asks Android for the normal PIN / fingerprint
 * prompt, and the screen closes once the phone is unlocked.
 */
public class IdleActivity extends Activity {
    static volatile boolean alive = false;

    private OuterScreenView face;
    private float dp;
    private final Random rnd = new Random();

    private final BroadcastReceiver unlocked = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { finishQuiet(); }
    };

    /** Slowly drifts the clock a few dp so the OLED doesn't burn in. */
    private final Runnable drift = new Runnable() {
        @Override public void run() {
            if (face != null) {
                face.setTranslationX((rnd.nextFloat() - 0.5f) * 24 * dp);
                face.setTranslationY((rnd.nextFloat() - 0.5f) * 40 * dp);
                face.postDelayed(this, 60_000);
            }
        }
    };

    static void maybeShow(Context c) {
        if (alive || !Prefs.idleEnabled(c)) return;
        AudioManager am = c.getSystemService(AudioManager.class);
        if (am != null && am.getMode() != AudioManager.MODE_NORMAL) return;   // ringing / in a call
        Intent i = new Intent(c, IdleActivity.class).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION
                | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        try { c.startActivity(i); } catch (Exception ignored) {}
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        alive = true;
        setShowWhenLocked(true);
        dp = getResources().getDisplayMetrics().density;

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF000000);

        DisplayMetrics m = getResources().getDisplayMetrics();
        int size = (int) (Math.min(m.widthPixels, m.heightPixels) * 0.86f);
        face = new OuterScreenView(this);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size, Gravity.CENTER);
        lp.bottomMargin = (int) (60 * dp);
        root.addView(face, lp);

        TextView hint = new TextView(this);
        hint.setText("タップでロック解除");       // "tap to unlock"
        hint.setTextLocale(Locale.JAPAN);
        hint.setTextColor(0xFF6B6B6B);
        hint.setTextSize(14);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        hp.bottomMargin = (int) (48 * dp);
        root.addView(hint, hp);

        root.setOnClickListener(v -> unlock());
        setContentView(root);

        IntentFilter f = new IntentFilter(Intent.ACTION_USER_PRESENT);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(unlocked, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(unlocked, f);
    }

    @Override protected void onResume() {
        super.onResume();
        WindowInsetsController c = getWindow().getInsetsController();
        if (c != null) {
            c.hide(WindowInsets.Type.systemBars());
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        }
        face.removeCallbacks(drift);
        face.post(drift);
    }

    @Override protected void onPause() {
        face.removeCallbacks(drift);
        super.onPause();
    }

    private void unlock() {
        KeyguardManager km = getSystemService(KeyguardManager.class);
        if (km != null && km.isKeyguardLocked()) {
            km.requestDismissKeyguard(this, new KeyguardManager.KeyguardDismissCallback() {
                @Override public void onDismissSucceeded() { finishQuiet(); }
            });
        } else {
            finishQuiet();
        }
    }

    @Override public void onBackPressed() { unlock(); }

    private void finishQuiet() {
        if (isFinishing()) return;
        finish();
        overridePendingTransition(0, 0);
    }

    @Override protected void onDestroy() {
        alive = false;
        try { unregisterReceiver(unlocked); } catch (Exception ignored) {}
        super.onDestroy();
    }
}
