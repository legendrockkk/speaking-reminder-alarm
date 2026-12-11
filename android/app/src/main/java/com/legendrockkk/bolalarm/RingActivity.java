package com.legendrockkk.bolalarm;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.speech.tts.TextToSpeech;
import android.media.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.Locale;
public class RingActivity extends Activity {
    TextToSpeech tts; Ringtone ringtone; Handler handler=new Handler(Looper.getMainLooper());
    Runnable repeat; Vibrator vib; String spoken; boolean stopped=false;
    protected void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        SharedPreferences p=getSharedPreferences(AlarmHelper.PREFS,MODE_PRIVATE);
        boolean priv=p.getBoolean("private",false);
        String title=p.getString("title","Reminder");
        spoken = priv ? "Pranay, ek private reminder hai. Kiya kya?"
                      : "Pranay, "+title+" karni hai. Kiya kya?";
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(56,56,56,56);
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.parseColor("#2A1660"),Color.parseColor("#0B0618"),Color.parseColor("#7A1042")});
        root.setBackground(bg);
        TextView bell=new TextView(this); bell.setText("🔔"); bell.setTextSize(72); bell.setGravity(Gravity.CENTER);
        TextView big=new TextView(this);
        big.setText(priv ? "🔒 Ek private\nreminder hai" : title);
        big.setTextSize(44); big.setTypeface(Typeface.DEFAULT_BOLD);
        big.setTextColor(Color.WHITE); big.setGravity(Gravity.CENTER);
        TextView sub=new TextView(this); sub.setText("Pranay, time ho gaya"); sub.setTextSize(19);
        sub.setTextColor(Color.parseColor("#C9C2E8")); sub.setGravity(Gravity.CENTER);
        Button done=btn("✅ Haan, ho gaya","#00D9A5",Color.BLACK);
        Button snooze=btn("😴 Snooze 5 min","#FFCF3F",Color.BLACK);
        root.addView(bell); root.addView(big); root.addView(sub);
        root.addView(space()); root.addView(done); root.addView(space()); root.addView(snooze);
        setContentView(root);
        ObjectAnimatorPulse(bell);
        vib=(Vibrator)getSystemService(VIBRATOR_SERVICE);
        if(vib!=null) vib.vibrate(VibrationEffect.createWaveform(new long[]{0,500,200,500,200,800},0));
        try{
            Uri uri=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if(uri==null) uri=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            ringtone=RingtoneManager.getRingtone(this,uri);
            if(ringtone!=null){
                if(Build.VERSION.SDK_INT>=28) ringtone.setLooping(true);
                ringtone.play();
            }
        }catch(Exception ignored){}
        tts=new TextToSpeech(this,status->{
            if(status==TextToSpeech.SUCCESS){
                int r=tts.setLanguage(new Locale("hi","IN"));
                if(r==TextToSpeech.LANG_MISSING_DATA||r==TextToSpeech.LANG_NOT_SUPPORTED) tts.setLanguage(Locale.ENGLISH);
                speakLoop();
            }
        });
        done.setOnClickListener(v->{
            SharedPreferences.Editor e=p.edit();
            if(p.getBoolean("daily",false)){
                long next=System.currentTimeMillis()+24L*60*60*1000;
                e.putLong("dueAt",next).putBoolean("pending",true).apply();
                AlarmHelper.schedule(this,next);
                Toast.makeText(this,"✅ Ho gaya! Kal phir yaad dilaunga",Toast.LENGTH_LONG).show();
            } else {
                e.putBoolean("pending",false).apply();
                Toast.makeText(this,"✅ Bahut badhiya, ho gaya!",Toast.LENGTH_LONG).show();
            }
            stopAll(); finish();
        });
        snooze.setOnClickListener(v->{
            long next=System.currentTimeMillis()+5L*60*1000;
            p.edit().putLong("dueAt",next).putBoolean("pending",true).apply();
            AlarmHelper.schedule(this,next);
            Toast.makeText(this,"😴 5 min snooze",Toast.LENGTH_SHORT).show();
            stopAll(); finish();
        });
    }
    Button btn(String t,String color,int tc){
        Button b=new Button(this); b.setText(t); b.setTextSize(21); b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(tc);
        GradientDrawable d=new GradientDrawable(); d.setColor(Color.parseColor(color)); d.setCornerRadius(60);
        b.setBackground(d);
        b.setLayoutParams(new LinearLayout.LayoutParams(-1,170));
        return b;
    }
    View space(){ View v=new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(-1,36)); return v; }
    void ObjectAnimatorPulse(View v){
        android.animation.ObjectAnimator sx=android.animation.ObjectAnimator.ofFloat(v,"scaleX",1f,1.18f,1f);
        android.animation.ObjectAnimator sy=android.animation.ObjectAnimator.ofFloat(v,"scaleY",1f,1.18f,1f);
        sx.setDuration(900); sy.setDuration(900);
        sx.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        sy.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        sx.start(); sy.start();
    }
    void speakLoop(){
        if(stopped) return;
        if(tts!=null) tts.speak(spoken,TextToSpeech.QUEUE_FLUSH,null,"bol");
        repeat=()->speakLoop();
        handler.postDelayed(repeat,6500);
    }
    void stopAll(){
        stopped=true; handler.removeCallbacksAndMessages(null);
        if(tts!=null){ tts.stop(); }
        if(ringtone!=null){ try{ ringtone.stop(); }catch(Exception ignored){} }
        if(vib!=null) vib.cancel();
        NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        nm.cancel(3003);
    }
    protected void onDestroy(){
        stopAll();
        if(tts!=null) tts.shutdown();
        super.onDestroy();
    }
    public void onBackPressed(){ /* alarm sirf Done/Snooze se band hoga */ }
}
