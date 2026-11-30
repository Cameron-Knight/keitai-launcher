package com.keitai.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.view.View;

import java.util.Calendar;
import java.util.Locale;

/**
 * The outer (back) screen, always in Japanese regardless of the system language.
 * Strings are hard-coded here instead of going through resources/locale, and the
 * paint's text locale is pinned to ja-JP so kanji use Japanese glyph shapes.
 *
 *   ▼ 圏 ▮▮▮     ▭▭▭
 *        20:51
 *     11月29日(日)
 *     マナーモード
 */
public class OuterScreenView extends View {
    private static final String[] YOUBI = {"日", "月", "火", "水", "木", "金", "土"};

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Runnable tick = new Runnable() {
        @Override public void run() { invalidate(); postDelayed(this, 10_000); }
    };

    public OuterScreenView(Context c) { this(c, null); }

    public OuterScreenView(Context c, AttributeSet a) {
        super(c, a);
        p.setTextLocale(Locale.JAPAN);
        p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
    }

    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); post(tick); }
    @Override protected void onDetachedFromWindow() { removeCallbacks(tick); super.onDetachedFromWindow(); }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float s = Math.min(w, h);
        float u = s / 128f;                       // 1 unit = 1px on the real 128×128 panel
        c.drawColor(0xFF000000);
        Context ctx = getContext();

        // --- pictograms ---
        int level = PictoDraw.signalLevel(ctx);
        PictoDraw.antenna(c, p, 5 * u, 17 * u, u, level, 0xFFFFFFFF);
        int[] bat = PictoDraw.battery(ctx);
        PictoDraw.battery(c, p, w - 5 * u, 17 * u, u, bat[0], bat[1] == 1, 0xFFFFFFFF);
        if (level == 0) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFF5A5A);
            p.setTextSize(11 * u);
            p.setFakeBoldText(true);
            p.setTextAlign(Paint.Align.LEFT);
            c.drawText("圏外", 34 * u, 17 * u, p);   // "out of service"
        }

        Calendar cal = Calendar.getInstance();
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);

        // --- time ---
        boolean h24 = DateFormat.is24HourFormat(ctx);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        String ampm = null;
        if (!h24) { ampm = hour < 12 ? "午前" : "午後"; hour = hour % 12 == 0 ? 12 : hour % 12; }
        String time = String.format(Locale.JAPAN, "%d:%02d", hour, cal.get(Calendar.MINUTE));
        p.setColor(0xFFFFFFFF);
        p.setFakeBoldText(false);
        p.setTextSize(40 * u);
        c.drawText(time, w / 2f, 64 * u, p);
        if (ampm != null) {
            p.setTextSize(11 * u);
            c.drawText(ampm, w / 2f, 30 * u, p);
        }

        // --- date: 11月29日(日) ---
        String date = (cal.get(Calendar.MONTH) + 1) + "月" + cal.get(Calendar.DAY_OF_MONTH) + "日("
                + YOUBI[cal.get(Calendar.DAY_OF_WEEK) - 1] + ")";
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        p.setColor(dow == Calendar.SUNDAY ? 0xFFFF6B6B : dow == Calendar.SATURDAY ? 0xFF6FA8FF : 0xFFDDDDDD);
        p.setTextSize(16 * u);
        c.drawText(date, w / 2f, 88 * u, p);

        // --- status line ---
        p.setColor(0xFFFFB300);
        p.setTextSize(13 * u);
        c.drawText(statusLine(ctx, bat), w / 2f, 115 * u, p);
    }

    private static String statusLine(Context ctx, int[] bat) {
        if (Torch.on) return "ライト点灯中";
        AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
        if (am != null && am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) return "マナーモード";
        if (bat[1] == 1) return bat[0] >= 100 ? "充電完了" : "充電中 " + bat[0] + "%";
        if (bat[0] <= 15) return "電池残量わずか";
        return "電池 " + bat[0] + "%";
    }
}
