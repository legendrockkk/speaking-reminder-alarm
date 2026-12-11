package com.legendrockkk.bolalarm;
import android.app.*;
import android.content.*;
import android.os.Build;
public class AlarmHelper {
    public static final String PREFS="bolalarm";
    public static void schedule(Context c, long dueAt){
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent i=new Intent(c,AlarmReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,1001,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        try{
            if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()){
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,dueAt,pi);
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,dueAt,pi);
            }
        }catch(Exception e){
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,dueAt,pi);
        }
    }
    public static void cancel(Context c){
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent i=new Intent(c,AlarmReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,1001,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
    }
    public static void ensureChannel(Context c){
        if(Build.VERSION.SDK_INT>=26){
            NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch=new NotificationChannel("alarm","Bol Alarm",NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Speaking reminder alarm");
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(ch);
        }
    }
}
