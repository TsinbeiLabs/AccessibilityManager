package com.tsinbei.accessibilitymanager;

import android.content.*; import android.os.*;
public final class BootReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context context, Intent intent) {
    String action=intent.getAction(); if(action==null) return;
    Context deviceContext=context.createDeviceProtectedStorageContext();
    android.content.SharedPreferences prefs=deviceContext.getSharedPreferences("settings", Context.MODE_PRIVATE);
    if(!prefs.getBoolean("daemon_enabled", true)) return;
    Intent service=new Intent(deviceContext, DaemonService.class);
    try { if(Build.VERSION.SDK_INT>=26) deviceContext.startForegroundService(service); else deviceContext.startService(service); } catch (RuntimeException ignored) { }
  }
}
