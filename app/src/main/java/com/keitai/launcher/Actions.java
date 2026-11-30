package com.keitai.launcher;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.provider.AlarmClock;
import android.provider.CallLog;
import android.provider.MediaStore;
import android.provider.Settings;
import android.widget.Toast;

/** Maps menu action ids to whatever app on the phone handles them. */
final class Actions {
    private Actions() {}

    static void run(Activity a, String act) {
        if (act.startsWith("sub:")) {
            start(a, new Intent(a, SubMenuActivity.class).putExtra("id", act.substring(4)));
            return;
        }
        if (act.startsWith("app:")) {
            ComponentName cn = ComponentName.unflattenFromString(act.substring(4));
            start(a, new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(cn).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return;
        }
        switch (act) {
            case "mail":       start(a, sel(Intent.CATEGORY_APP_MESSAGING)); break;
            case "web":        start(a, sel(Intent.CATEGORY_APP_BROWSER)); break;
            case "camera":     start(a, new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)); break;
            case "contacts":   start(a, sel(Intent.CATEGORY_APP_CONTACTS)); break;
            case "gallery":    start(a, sel(Intent.CATEGORY_APP_GALLERY)); break;
            case "downloads":  start(a, new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)); break;
            case "recorder":   start(a, new Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION)); break;
            case "music":      start(a, sel(Intent.CATEGORY_APP_MUSIC)); break;
            case "maps":       start(a, sel(Intent.CATEGORY_APP_MAPS)); break;
            case "calendar":   start(a, sel(Intent.CATEGORY_APP_CALENDAR)); break;
            case "calculator": start(a, sel(Intent.CATEGORY_APP_CALCULATOR)); break;
            case "alarm":      start(a, new Intent(AlarmClock.ACTION_SHOW_ALARMS)); break;
            case "timer":      start(a, new Intent(AlarmClock.ACTION_SHOW_TIMERS)); break;
            case "calllog":
                if (!tryStart(a, new Intent(Intent.ACTION_VIEW).setType(CallLog.Calls.CONTENT_TYPE)))
                    start(a, new Intent(Intent.ACTION_DIAL));
                break;
            case "settings":   start(a, new Intent(Settings.ACTION_SETTINGS)); break;
            case "wifi":       start(a, new Intent(Settings.ACTION_WIFI_SETTINGS)); break;
            case "sound":      start(a, new Intent(Settings.ACTION_SOUND_SETTINGS)); break;
            case "home":       start(a, new Intent(Settings.ACTION_HOME_SETTINGS)); break;
            case "diag":       start(a, new Intent(a, DiagnosticsActivity.class)); break;
            case "torch":      Torch.toggle(a); break;
            case "dial":       start(a, new Intent(Intent.ACTION_DIAL)); break;
            case "idle": {
                boolean on = !Prefs.idleEnabled(a);
                Prefs.setIdle(a, on);
                toast(a, on ? "Lock screen clock ON — lock the phone to see it" : "Lock screen clock OFF");
                a.recreate();
                break;
            }
            case "theme":
                Prefs.setTheme(a, (Palette.index(a) + 1) % Palette.ALL.length);
                a.recreate();
                break;
            default:
                toast(a, "Not available");
        }
    }

    /** Opens the dialer with the typed digit already entered, like a real keitai. */
    static void dial(Activity a, String digits) {
        start(a, new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", digits, null)));
    }

    private static Intent sel(String category) {
        return Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, category);
    }

    private static boolean tryStart(Activity a, Intent i) {
        try {
            a.startActivity(i);
            a.overridePendingTransition(0, 0);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            return false;
        }
    }

    private static void start(Activity a, Intent i) {
        if (!tryStart(a, i)) toast(a, "No app for this on your phone");
    }

    private static void toast(Activity a, String s) { Toast.makeText(a, s, Toast.LENGTH_SHORT).show(); }
}
