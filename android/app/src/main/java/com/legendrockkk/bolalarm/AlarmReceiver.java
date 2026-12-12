package com.legendrockkk.bolalarm;
import android.content.*;
import android.os.Build;
public class AlarmReceiver extends BroadcastReceiver {
    public void onReceive(Context c, Intent intent) {
        long id = intent.getLongExtra("id", -1);
        Intent svc = new Intent(c, RingService.class);
        svc.putExtra("id", id);
        if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(svc);
        else c.startService(svc);
    }
}
