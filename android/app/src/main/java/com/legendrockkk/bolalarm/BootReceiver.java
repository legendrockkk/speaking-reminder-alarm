package com.legendrockkk.bolalarm;
import android.content.*;
public class BootReceiver extends BroadcastReceiver {
    public void onReceive(Context c, Intent intent) {
        AlarmHelper.scheduleAll(c);
    }
}
