package com.tsinbei.accessibilitymanager;

import android.app.*; import android.content.*; import android.os.*;
public final class DaemonService extends Service {
  private static final int ID=1001;
  @Override public void onCreate(){ super.onCreate(); if(Build.VERSION.SDK_INT>=26){ NotificationChannel c=new NotificationChannel("accessibility_manager","Accessibility Manager",NotificationManager.IMPORTANCE_LOW); getSystemService(NotificationManager.class).createNotificationChannel(c); startForeground(ID,new Notification.Builder(this,"accessibility_manager").setSmallIcon(android.R.drawable.ic_menu_info_details).setContentTitle("Accessibility Manager").setContentText("Monitoring accessibility services").setOngoing(true).build()); } }
  @Override public int onStartCommand(Intent i,int flags,int id){ return START_STICKY; }
  @Override public IBinder onBind(Intent i){ return null; }
}
