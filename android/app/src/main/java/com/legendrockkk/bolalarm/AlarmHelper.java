package com.legendrockkk.bolalarm;
import android.app.*;
import android.content.*;
import android.os.Build;
public class AlarmHelper {
    public static final String PREFS = AlarmStore.PREFS;
    static PendingIntent pending(Context c, long id) {
        Intent i = new Intent(c, AlarmReceiver.class);
        i.putExtra("id", id);
        return PendingIntent.getBroadcast(c, (int) (id % 100000) + 1000, i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    public static void schedule(Context c, AlarmStore.Alarm a) {
        if (!a.enabled) { cancel(c, a.id); return; }
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        long due = a.nextDue();
        PendingIntent pi = pending(c, a.id);
        try {
            Intent show = new Intent(c, MainActivity.class);
            PendingIntent showPi = PendingIntent.getActivity(c, 77, show,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(due, showPi), pi);
        } catch (Exception e) {
            try { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, pi); }
            catch (Exception e2) { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, pi); }
        }
    }
    public static void cancel(Context c, long id) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pending(c, id));
    }
    public static void scheduleAll(Context c) {
        for (AlarmStore.Alarm a : AlarmStore.load(c)) if (a.enabled) schedule(c, a);
    }
    public static void finish(Context c, long id, boolean snooze) {
        AlarmStore.Alarm a = AlarmStore.find(c, id);
        if (a == null) return;
        if (snooze) { a.dueAt = System.currentTimeMillis() + 5L * 60 * 1000; a.enabled = true; }
        else if (a.daily) { a.dueAt = 0; a.enabled = true; }
        else { a.dueAt = 0; a.enabled = false; }
        AlarmStore.update(c, a);
        if (a.enabled) schedule(c, a); else cancel(c, a.id);
    }
    public static void ensureChannel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel("alarm", "Bol Alarm", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Speaking reminder alarm");
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            ch.setSound(null, null);
            nm.createNotificationChannel(ch);
        }
    }
}
