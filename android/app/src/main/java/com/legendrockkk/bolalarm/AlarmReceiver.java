package com.legendrockkk.bolalarm;
import android.app.*;
import android.content.*;
import android.os.Build;
public class AlarmReceiver extends BroadcastReceiver {
    public void onReceive(Context c, Intent intent){
        AlarmHelper.ensureChannel(c);
        SharedPreferences p=c.getSharedPreferences(AlarmHelper.PREFS,Context.MODE_PRIVATE);
        boolean priv=p.getBoolean("private",false);
        String title=p.getString("title","Reminder");
        Intent ring=new Intent(c,RingActivity.class);
        ring.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent full=PendingIntent.getActivity(c,2002,ring,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT>=26
            ? new Notification.Builder(c,"alarm")
            : new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_launcher)
         .setContentTitle("🔔 Bol Alarm")
         .setContentText(priv ? "Ek private reminder hai" : title)
         .setCategory(Notification.CATEGORY_ALARM)
         .setVisibility(Notification.VISIBILITY_PUBLIC)
         .setPriority(Notification.PRIORITY_MAX)
         .setOngoing(true)
         .setAutoCancel(false)
         .setFullScreenIntent(full,true)
         .setContentIntent(full);
        NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify(3003,b.build());
        try{ c.startActivity(ring); }catch(Exception ignored){}
    }
}
