package com.keitai.launcher;

import android.content.Context;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.widget.Toast;

/** Keitai-style "mobile light". setTorchMode needs no permission. */
final class Torch {
    private Torch() {}
    static volatile boolean on = false;
    private static boolean callbackRegistered = false;

    static void toggle(Context ctx) {
        CameraManager cm = (CameraManager) ctx.getSystemService(Context.CAMERA_SERVICE);
        try {
            String id = flashId(cm);
            if (id == null) { toast(ctx, "No light on this phone"); return; }
            if (!callbackRegistered) {
                cm.registerTorchCallback(new CameraManager.TorchCallback() {
                    @Override public void onTorchModeChanged(String cameraId, boolean enabled) { on = enabled; }
                }, null);
                callbackRegistered = true;
            }
            cm.setTorchMode(id, !on);
            on = !on;
            toast(ctx, on ? "Light ON" : "Light OFF");
        } catch (Exception e) {
            toast(ctx, "Light unavailable");
        }
    }

    private static String flashId(CameraManager cm) throws Exception {
        for (String id : cm.getCameraIdList()) {
            Boolean f = cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
            if (f != null && f) return id;
        }
        return null;
    }

    private static void toast(Context c, String s) { Toast.makeText(c, s, Toast.LENGTH_SHORT).show(); }
}
