package com.legendrockkk.bolalarm;
import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;
import android.speech.tts.TextToSpeech;
import android.media.*;
import android.net.Uri;
import java.util.Locale;
public class RingService extends Service {
    TextToSpeech tts; Handler handler = new Handler(Looper.getMainLooper());
    Vibrator vib; PowerManager.WakeLock wake; String spoken = ""; boolean stopped = false;
    Ringtone ringtone; boolean priv = false;
    public IBinder onBind(Intent i) { return null; }
    public int onStartCommand(Intent intent, int flags, int startId) {
        handler.removeCallbacksAndMessages(null); // dobara start ho to purane loop band
        long id = intent != null ? intent.getLongExtra("id", -1) : -1;
        AlarmStore.Alarm a = AlarmStore.find(this, id);
        String title = a != null ? a.title : "Reminder";
        priv = a != null && a.priv;
        spoken = priv ? "Pranay, ek private reminder hai. Kiya kya?"
                      : "Pranay, " + title + " karni hai. Kiya kya?";
        AlarmHelper.ensureChannel(this);
        Intent ring = new Intent(this, RingActivity.class);
        ring.putExtra("id", id);
        ring.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent full = PendingIntent.getActivity(this, 2002, ring,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, "alarm") : new Notification.Builder(this);
        b.setSmallIcon(R.drawable.ic_launcher)
         .setContentTitle("🔔 Bol Alarm")
         .setContentText(priv ? "Ek private reminder hai" : title)
         .setCategory(Notification.CATEGORY_ALARM)
         .setVisibility(Notification.VISIBILITY_PUBLIC)
         .setPriority(Notification.PRIORITY_MAX)
         .setOngoing(true).setAutoCancel(false)
         .setFullScreenIntent(full, true).setContentIntent(full)
         .addAction(0, "✅ Ho gaya", actionPi(id, "done", 3001))
         .addAction(0, "😴 5 min snooze", actionPi(id, "snooze", 3002));
        if (Build.VERSION.SDK_INT >= 34)
            startForeground(3003, b.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(3003, b.build());
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        wake = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "bolalarm:ring");
        wake.acquire(10 * 60 * 1000L);
        vib = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vib != null) vib.vibrate(VibrationEffect.createWaveform(new long[]{0, 500, 200, 500, 200, 800}, 0));
        if (priv) {
            // Private: label nahi bolega, sirf phone ka default alarm ringtone
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            ringtone = RingtoneManager.getRingtone(this, uri);
            if (ringtone != null) {
                AudioAttributes aa = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
                ringtone.setAudioAttributes(aa);
                if (Build.VERSION.SDK_INT >= 28) ringtone.setLooping(true);
                ringtone.play();
                handler.postDelayed(this::ringLoop, 3000);
            }
        } else if (tts == null) {
            tts = new TextToSpeech(this, status -> {
                if (status == TextToSpeech.SUCCESS && !stopped) {
                    int r = tts.setLanguage(new Locale("hi", "IN"));
                    if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED)
                        tts.setLanguage(Locale.getDefault());
                    tts.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
                    speakLoop();
                }
            });
        } else speakLoop();
        try { startActivity(ring); } catch (Exception ignored) {}
        return START_NOT_STICKY;
    }
    PendingIntent actionPi(long id, String act, int req) {
        Intent i = new Intent(this, ActionReceiver.class);
        i.setAction(act); i.putExtra("id", id);
        return PendingIntent.getBroadcast(this, req, i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    void ringLoop() {
        if (stopped) return;
        if (ringtone != null && !ringtone.isPlaying()) ringtone.play();
        handler.postDelayed(this::ringLoop, 3000);
    }
    void speakLoop() {
        if (stopped) return;
        if (tts != null) tts.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, "bol");
        handler.postDelayed(this::speakLoop, 6000);
    }
    public void onDestroy() {
        stopped = true;
        handler.removeCallbacksAndMessages(null);
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        if (ringtone != null) { ringtone.stop(); ringtone = null; }
        if (vib != null) vib.cancel();
        if (wake != null && wake.isHeld()) wake.release();
        super.onDestroy();
    }
}
