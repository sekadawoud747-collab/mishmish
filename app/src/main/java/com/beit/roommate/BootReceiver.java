package com.beit.roommate;
import android.content.*;
import android.provider.Settings;

public class BootReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) {
    if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) && Settings.canDrawOverlays(c)
        && c.getSharedPreferences("pet", Context.MODE_PRIVATE).getBoolean("on", false))
      c.startForegroundService(new Intent(c, PetService.class));
  }
}
