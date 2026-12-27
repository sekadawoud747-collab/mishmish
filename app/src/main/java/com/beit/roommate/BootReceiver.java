package com.beit.roommate;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

/* loaded from: classes2.dex */
public class BootReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context c, Intent i) {
        if ("android.intent.action.BOOT_COMPLETED".equals(i.getAction()) && Settings.canDrawOverlays(c) && c.getSharedPreferences("pet", 0).getBoolean("on", false)) {
            c.startForegroundService(new Intent(c, (Class<?>) PetService.class));
        }
    }
}
