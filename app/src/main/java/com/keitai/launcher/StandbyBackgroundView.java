package com.keitai.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

/** Default docomo-style standby wallpaper: gradient with sweeping light bands. */
public class StandbyBackgroundView extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private Palette pal;

    public StandbyBackgroundView(Context c, AttributeSet a) {
        super(c, a);
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(1.5f * getResources().getDisplayMetrics().density);
    }

    void setPalette(Palette p) { pal = p; invalidate(); }

    @Override protected void onDraw(Canvas c) {
        if (pal == null) return;
        float w = getWidth(), h = getHeight();
        fill.setShader(new LinearGradient(0, 0, 0, h, pal.bgTop, pal.bgBottom, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, fill);
        fill.setShader(null);

        int[] alphas = {50, 80, 120, 170};
        for (int i = 0; i < 4; i++) {
            float y0 = h * (0.50f + i * 0.085f);
            path.reset();
            path.moveTo(0, y0 + h * 0.12f);
            path.cubicTo(w * 0.30f, y0 - h * 0.14f, w * 0.62f, y0 + h * 0.22f, w, y0 - h * 0.10f);
            path.lineTo(w, h);
            path.lineTo(0, h);
            path.close();
            int col = (pal.wave & 0x00FFFFFF) | (alphas[i] << 24);
            fill.setShader(new LinearGradient(0, y0 - h * 0.1f, w, y0 + h * 0.2f,
                    col, (col & 0x00FFFFFF) | ((alphas[i] / 3) << 24), Shader.TileMode.CLAMP));
            c.drawPath(path, fill);
            fill.setShader(null);

            path.reset();
            path.moveTo(0, y0 + h * 0.12f);
            path.cubicTo(w * 0.30f, y0 - h * 0.14f, w * 0.62f, y0 + h * 0.22f, w, y0 - h * 0.10f);
            edge.setColor(0x40FFFFFF);
            c.drawPath(path, edge);
        }
    }
}
