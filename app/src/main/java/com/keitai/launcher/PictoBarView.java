package com.keitai.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.view.View;

import java.util.Date;

/** The thin keitai pictogram row: antenna, battery, time. */
public class PictoBarView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float u;
    private int color = 0xFFFFFFFF;
    private int bg = 0;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            invalidate();
            postDelayed(this, 15_000);
        }
    };

    public PictoBarView(Context c, AttributeSet a) {
        super(c, a);
        u = getResources().getDisplayMetrics().density;
    }

    void setColors(int fg, int background) { color = fg; bg = background; invalidate(); }

    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); post(tick); }
    @Override protected void onDetachedFromWindow() { removeCallbacks(tick); super.onDetachedFromWindow(); }

    @Override protected void onDraw(Canvas c) {
        if (bg != 0) c.drawColor(bg);
        float h = getHeight(), w = getWidth();
        float base = h - 5 * u;
        Context ctx = getContext();
        PictoDraw.antenna(c, p, 8 * u, base, u, PictoDraw.signalLevel(ctx), color);

        String time = DateFormat.is24HourFormat(ctx)
                ? DateFormat.format("H:mm", new Date()).toString()
                : DateFormat.format("h:mm", new Date()).toString();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        p.setTextSize(12 * u);
        p.setFakeBoldText(true);
        p.setTextAlign(Paint.Align.RIGHT);
        c.drawText(time, w - 8 * u, base, p);
        float tw = p.measureText(time);

        int[] b = PictoDraw.battery(ctx);
        PictoDraw.battery(c, p, w - 14 * u - tw, base, u, b[0], b[1] == 1, color);
    }
}
