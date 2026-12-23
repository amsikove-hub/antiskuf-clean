package com.antiskuf.app;
import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;
public final class RunService extends Service {
 private static OutdoorTracker tracker;static long endedAt;private static boolean armed;private static String sport="Бег";
 static void arm(OutdoorTracker t,String name){tracker=t;sport=name;armed=true;endedAt=0;}
 static boolean armed(){return armed;}
 static void disarm(){armed=false;tracker=null;endedAt=0;}
 @Override public IBinder onBind(Intent intent){return null;}
 @Override public int onStartCommand(Intent intent,int flags,int startId){
  if(!armed||tracker==null){stopSelf();return START_NOT_STICKY;}
  try{
   NotificationManager nm=getSystemService(NotificationManager.class);
   nm.createNotificationChannel(new NotificationChannel("run_recording","Запись тренировки",NotificationManager.IMPORTANCE_LOW));
   Intent open=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
   PendingIntent pi=PendingIntent.getActivity(this,29,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   Notification n=new Notification.Builder(this,"run_recording").setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentTitle("АНТИСКУФ • "+sport).setContentText("Маршрут записывается. Нажми, чтобы открыть тренировку.").setContentIntent(pi).setOngoing(true).setOnlyAlertOnce(true).build();
   if(Build.VERSION.SDK_INT>=29)startForeground(290,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);else startForeground(290,n);
  }catch(RuntimeException e){fail();stopSelf();}
  return START_NOT_STICKY;
 }
 private void fail(){if(armed){endedAt=SystemClock.elapsedRealtime();if(tracker!=null){tracker.setPreview(false);tracker.stop();}tracker=null;armed=false;}}
 @Override public void onDestroy(){fail();super.onDestroy();}
}
