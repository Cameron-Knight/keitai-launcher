package com.keitai.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;

/** Glossy rounded "chip" with a white line icon — the 2000s FOMA menu look. */
public class IconChipView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private int color = 0xFF888888;
    private Drawable icon;

    public IconChipView(Context c, AttributeSet a) { super(c, a); }

    void set(int chipColor, int iconRes) {
        color = chipColor;
        icon = getContext().getDrawable(iconRes);
        if (icon != null) {
            icon = icon.mutate();
            icon.setColorFilter(new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN));
        }
        invalidate();
    }

    private static int shade(int c, float f) {
        int r = Math.min(255, Math.max(0, (int) (Color.red(c) * f)));
        int g = Math.min(255, Math.max(0, (int) (Color.green(c) * f)));
        int b = Math.min(255, Math.max(0, (int) (Color.blue(c) * f)));
        return Color.argb(255, r, g, b);
    }

    private static int lighten(int c, float t) {
        return Color.argb(255,
                (int) (Color.red(c) + (255 - Color.red(c)) * t),
                (int) (Color.green(c) + (255 - Color.green(c)) * t),
                (int) (Color.blue(c) + (255 - Color.blue(c)) * t));
    }

    @Override protected void onDraw(Canvas c) {
        float s = Math.min(getWidth(), getHeight());
        float l = (getWidth() - s) / 2f, t = (getHeight() - s) / 2f;
        float rad = s * 0.24f;
        r.set(l + 1, t + 1, l + s - 1, t + s - 1);

        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, t, 0, t + s, lighten(color, 0.25f), shade(color, 0.72f), Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rad, rad, p);

        // top gloss
        RectF g = new RectF(r.left + s * 0.06f, r.top + s * 0.04f, r.right - s * 0.06f, r.top + s * 0.50f);
        p.setShader(new LinearGradient(0, g.top, 0, g.bottom, 0x88FFFFFF, 0x10FFFFFF, Shader.TileMode.CLAMP));
        c.drawRoundRect(g, rad * 0.8f, rad * 0.8f, p);
        p.setShader(null);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f, s * 0.025f));
        p.setColor(shade(color, 0.55f));
        c.drawRoundRect(r, rad, rad, p);

        if (icon != null) {
            int is = (int) (s * 0.58f);
            int il = (int) (l + (s - is) / 2f), it = (int) (t + (s - is) / 2f);
            icon.setBounds(il, it, il + is, it + is);
            icon.draw(c);
        }
    }
}
