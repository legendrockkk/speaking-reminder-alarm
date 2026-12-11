package com.legendrockkk.bolalarm;
import android.content.*;
public class BootReceiver extends BroadcastReceiver {
    public void onReceive(Context c, Intent intent){
        SharedPreferences p=c.getSharedPreferences(AlarmHelper.PREFS,Context.MODE_PRIVATE);
        long due=p.getLong("dueAt",0);
        if(due>0 && p.getBoolean("pending",false)){
            AlarmHelper.schedule(c, Math.max(due, System.currentTimeMillis()+5000));
        }
    }
}
