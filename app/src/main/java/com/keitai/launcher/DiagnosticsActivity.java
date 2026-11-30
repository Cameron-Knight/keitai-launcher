package com.keitai.launcher;

import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Display;
import android.view.KeyEvent;
import android.widget.TextView;

/**
 * "Outer Screen Check": shows whether Android exposes the S22's outer panel to apps,
 * previews what would be drawn there, and echoes key codes (to tune the key map).
 */
public class DiagnosticsActivity extends KeitaiActivity {
    private TextView info;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_diag);
        applyChrome("Outer Screen Check", false);
        setSoftKeys("Refresh", "", "Back");
        info = findViewById(R.id.info);
        info.setTextColor(pal.text);
        ((TextView) findViewById(R.id.preview_label)).setTextColor(pal.subText);
        refresh();
    }

    @Override protected void onSoftLeft() { refresh(); }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        boolean handled = super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_UP && !isFinishing()) refresh();
        return handled;
    }

    @SuppressWarnings("deprecation")
    private void refresh() {
        DisplayManager dm = getSystemService(DisplayManager.class);
        StringBuilder sb = new StringBuilder();
        sb.append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
          .append(" · Android ").append(Build.VERSION.RELEASE).append("\n\n");

        sb.append("Displays visible to apps:\n");
        for (Display d : dm.getDisplays()) {
            Point pt = new Point();
            d.getRealSize(pt);
            sb.append(" #").append(d.getDisplayId()).append(' ').append(d.getName())
              .append("  ").append(pt.x).append('×').append(pt.y)
              .append("  ").append(state(d.getState()));
            if ((d.getFlags() & Display.FLAG_PRESENTATION) != 0) sb.append("  [presentation]");
            if ((d.getFlags() & Display.FLAG_PRIVATE) != 0) sb.append("  [private]");
            sb.append('\n');
        }

        Display outer = MainActivity.findOuter(dm);
        sb.append('\n');
        if (outer != null) {
            sb.append("RESULT: outer screen FOUND (#").append(outer.getDisplayId())
              .append(").\nWith Keitai set as Home, the Japanese clock above is mirrored onto it.\n");
        } else {
            sb.append("RESULT: only the inner screen is visible.\n")
              .append("CAT's firmware is driving the outer screen directly, so no app can draw on it ")
              .append("without root. The preview above is what it would show.\n");
        }

        sb.append("\nLast key: ");
        if (KeyLog.lastKeyCode < 0) sb.append("(press any key)");
        else sb.append(KeyEvent.keyCodeToString(KeyLog.lastKeyCode))
               .append("  code=").append(KeyLog.lastKeyCode)
               .append("  scan=").append(KeyLog.lastScanCode);
        sb.append('\n');
        info.setText(sb);
        findViewById(R.id.preview).invalidate();
    }

    private static String state(int s) {
        switch (s) {
            case Display.STATE_ON: return "on";
            case Display.STATE_OFF: return "off";
            case Display.STATE_DOZE: return "doze";
            case Display.STATE_DOZE_SUSPEND: return "doze-suspend";
            default: return "state " + s;
        }
    }
}
