package com.keitai.launcher;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.BatteryManager;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;

/** Shared pictogram drawing (antenna + battery) for the inner bar and the outer screen. */
final class PictoDraw {
    private PictoDraw() {}

    /** Antenna glyph + 4 bars. (x, base) = bottom-left; u = one unit (~1dp). */
    static float antenna(Canvas c, Paint p, float x, float base, float u, int level, int color) {
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.4f * u);
        float top = base - 13 * u;
        c.drawLine(x + 3 * u, base, x + 3 * u, top, p);
        c.drawLine(x, top, x + 3 * u, top + 4 * u, p);
        c.drawLine(x + 6 * u, top, x + 3 * u, top + 4 * u, p);
        c.drawLine(x, top, x + 6 * u, top, p);
        p.setStyle(Paint.Style.FILL);
        float bx = x + 9 * u;
        for (int i = 0; i < 4; i++) {
            float bh = (i + 1) * 3.2f * u;
            p.setAlpha(i < level ? 255 : 60);
            c.drawRect(bx, base - bh, bx + 3 * u, base, p);
            bx += 4.5f * u;
        }
        p.setAlpha(255);
        return bx; // right edge
    }

    /** Battery outline + fill. Returns left edge. (right, base) = bottom-right corner. */
    static float battery(Canvas c, Paint p, float right, float base, float u, int pct, boolean charging, int color) {
        float w = 19 * u, h = 10 * u;
        float left = right - w;
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.3f * u);
        c.drawRect(left, base - h, right - 2 * u, base, p);
        p.setStyle(Paint.Style.FILL);
        c.drawRect(right - 2 * u, base - h * 0.7f, right, base - h * 0.3f, p);
        // three segments, keitai style
        int segs = pct >= 67 ? 3 : pct >= 34 ? 2 : pct >= 10 ? 1 : 0;
        float inner = (w - 2 * u) - 4 * u;
        float sw = (inner - 2 * u) / 3f;
        for (int i = 0; i < segs; i++) {
            float sx = left + 2 * u + i * (sw + u);
            c.drawRect(sx, base - h + 2 * u, sx + sw, base - 2 * u, p);
        }
        if (charging) {
            p.setColor(0xFFFFC21C);
            float cx = left + (w - 2 * u) / 2f;
            c.drawLine(cx + u, base - h - u, cx - 2 * u, base - h / 2, p);
            c.drawLine(cx - 2 * u, base - h / 2, cx + 2 * u, base - h / 2, p);
            c.drawLine(cx + 2 * u, base - h / 2, cx - u, base + u, p);
        }
        return left;
    }

    static int signalLevel(Context ctx) {
        try {
            TelephonyManager tm = (TelephonyManager) ctx.getSystemService(Context.TELEPHONY_SERVICE);
            SignalStrength s = tm == null ? null : tm.getSignalStrength();
            return s == null ? 0 : Math.max(0, Math.min(4, s.getLevel()));
        } catch (Exception e) {
            return 0;
        }
    }

    /** {percent, charging(0/1)} from the sticky battery broadcast. */
    static int[] battery(Context ctx) {
        Intent i = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return new int[]{100, 0};
        int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 100);
        int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int status = i.getIntExtra(BatteryManager.EXTRA_STATUS, 0);
        boolean chg = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL;
        return new int[]{scale > 0 ? level * 100 / scale : 100, chg ? 1 : 0};
    }
}
