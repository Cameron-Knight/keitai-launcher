package com.keitai.launcher;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Menu structure, laid out like a docomo FOMA main menu (3×4, keyed 1–9 * 0 #). */
final class Menus {
    private Menus() {}

    static final class Item {
        final String label, action;
        final int icon, color;
        Item(String label, int icon, int color, String action) {
            this.label = label; this.icon = icon; this.color = color; this.action = action;
        }
    }

    static final class Entry {
        final String label, action;
        Entry(String label, String action) { this.label = label; this.action = action; }
    }

    /** Key label for grid position: 1..9, *, 0, #. */
    static final String[] KEYS = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#"};

    static final Item[] MAIN = {
        new Item("Mail",      R.drawable.ic_mail,   0xFFFF8A00, "mail"),
        new Item("Web",       R.drawable.ic_web,    0xFF2C7BE5, "web"),
        new Item("Camera",    R.drawable.ic_camera, 0xFF4A4F5A, "camera"),
        new Item("Phonebook", R.drawable.ic_book,   0xFF2FA84F, "contacts"),
        new Item("Data BOX",  R.drawable.ic_folder, 0xFFE0A800, "sub:databox"),
        new Item("Music",     R.drawable.ic_music,  0xFFE5437A, "music"),
        new Item("LifeKit",   R.drawable.ic_pin,    0xFF13A89E, "sub:lifekit"),
        new Item("Tools",     R.drawable.ic_tools,  0xFF9C6B3F, "sub:tools"),
        new Item("Settings",  R.drawable.ic_gear,   0xFF6C7A89, "sub:settings"),
        new Item("Apps",      R.drawable.ic_apps,   0xFF7B4FD6, "sub:apps"),
        new Item("Call Log",  R.drawable.ic_phone,  0xFFE03A3A, "calllog"),
        new Item("Alarm",     R.drawable.ic_clock,  0xFF3F51B5, "alarm"),
    };

    static String title(String id) {
        switch (id) {
            case "databox":  return "Data BOX";
            case "lifekit":  return "LifeKit";
            case "tools":    return "Tools";
            case "settings": return "Settings";
            case "apps":     return "Apps";
            default:         return "Menu";
        }
    }

    static List<Entry> sub(Context c, String id) {
        List<Entry> l = new ArrayList<>();
        switch (id) {
            case "databox":
                l.add(new Entry("My Pictures", "gallery"));
                l.add(new Entry("Downloads", "downloads"));
                l.add(new Entry("Voice Memos", "recorder"));
                l.add(new Entry("Music", "music"));
                break;
            case "lifekit":
                l.add(new Entry("Map", "maps"));
                l.add(new Entry("Schedule", "calendar"));
                l.add(new Entry("Alarm Clock", "alarm"));
                l.add(new Entry("Timer", "timer"));
                break;
            case "tools":
                l.add(new Entry("Calculator", "calculator"));
                l.add(new Entry("Mobile Light", "torch"));
                l.add(new Entry("Schedule", "calendar"));
                l.add(new Entry("Timer / Stopwatch", "timer"));
                l.add(new Entry("Voice Recorder", "recorder"));
                break;
            case "settings":
                l.add(new Entry("Menu Color: " + Palette.get(c).name, "theme"));
                l.add(new Entry("Lock Screen Clock: " + (Prefs.idleEnabled(c) ? "On" : "Off"), "idle"));
                l.add(new Entry("Sound / Manner Mode", "sound"));
                l.add(new Entry("Wi-Fi", "wifi"));
                l.add(new Entry("Phone Settings", "settings"));
                l.add(new Entry("Default Home App", "home"));
                l.add(new Entry("Outer Screen Check", "diag"));
                break;
            case "apps":
                l.addAll(apps(c));
                break;
        }
        return l;
    }

    /** Every launchable app, alphabetical. Tucked behind the * key on purpose. */
    private static List<Entry> apps(Context c) {
        PackageManager pm = c.getPackageManager();
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> ris = pm.queryIntentActivities(i, 0);
        List<Entry> out = new ArrayList<>();
        for (ResolveInfo ri : ris) {
            if (ri.activityInfo == null || c.getPackageName().equals(ri.activityInfo.packageName)) continue;
            String label = String.valueOf(ri.loadLabel(pm));
            out.add(new Entry(label, "app:" + ri.activityInfo.packageName + "/" + ri.activityInfo.name));
        }
        Collections.sort(out, (a, b) -> a.label.compareToIgnoreCase(b.label));
        return out;
    }
}
