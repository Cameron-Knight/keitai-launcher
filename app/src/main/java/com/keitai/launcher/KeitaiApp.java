package com.keitai.launcher;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;

/**
 * Listens for the screen turning off and puts the idle clock in place on top of the
 * lock screen, so it is already there the moment the phone wakes. Launching at
 * screen-off (not screen-on) means alarm and incoming-call screens still land on top.
 */
public class KeitaiApp extends Application {
    @Override public void onCreate() {
        super.onCreate();
        BroadcastReceiver r = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) { IdleActivity.maybeShow(c); }
        };
        IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(r, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(r, f);
    }
}
