package com.legendrockkk.bolalarm;
import android.content.*;
public class ActionReceiver extends BroadcastReceiver {
    public void onReceive(Context c, Intent intent) {
        long id = intent.getLongExtra("id", -1);
        boolean snooze = "snooze".equals(intent.getAction());
        AlarmHelper.finish(c, id, snooze);
        c.stopService(new Intent(c, RingService.class));
    }
}
