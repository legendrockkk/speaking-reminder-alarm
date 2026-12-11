package com.legendrockkk.bolalarm;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
public class MainActivity extends Activity {
    EditText titleIn, minIn; Switch privateSw, dailySw; TextView status;
    protected void onCreate(Bundle b){
        super.onCreate(b);
        AlarmHelper.ensureChannel(this);
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);
        }
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(52,64,52,64);
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.parseColor("#2A1660"),Color.parseColor("#0B0618"),Color.parseColor("#063B4D")});
        root.setBackground(bg);
        TextView bell=new TextView(this); bell.setText("🔔"); bell.setTextSize(64); bell.setGravity(Gravity.CENTER);
        TextView h=new TextView(this); h.setText("Bol Alarm"); h.setTextSize(38);
        h.setTypeface(Typeface.DEFAULT_BOLD); h.setTextColor(Color.WHITE); h.setGravity(Gravity.CENTER);
        TextView sub=new TextView(this);
        sub.setText("Background me bhi bolega");
        sub.setTextSize(16); sub.setTextColor(Color.parseColor("#C9C2E8")); sub.setGravity(Gravity.CENTER);
        titleIn=input("Kya yaad dilana hai?");
        minIn=input("Kitne minute baad?");
        minIn.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        LinearLayout chips=new LinearLayout(this); chips.setOrientation(LinearLayout.HORIZONTAL);
        for(int m:new int[]{1,5,10,30}){
            Button c=btn(m+" min","#241547",Color.WHITE); c.setTextSize(15);
            c.setLayoutParams(new LinearLayout.LayoutParams(0,120,1));
            c.setOnClickListener(v->minIn.setText(String.valueOf(m)));
            chips.addView(c);
        }
        privateSw=sw("🔒 Private");
        dailySw=sw("🔁 Roz");
        Button set=btn("⏰ Lagao","#FF4D8D",Color.WHITE);
        Button cancel=btn("✖ Cancel","#241547",Color.WHITE);
        Button perm=btn("⚙️ Permission","#241547",Color.parseColor("#FFCF3F"));
        status=new TextView(this); status.setTextSize(16);
        status.setTextColor(Color.parseColor("#00D9A5")); status.setGravity(Gravity.CENTER);
        root.addView(bell); root.addView(h); root.addView(sub); root.addView(space());
        root.addView(titleIn); root.addView(space()); root.addView(minIn); root.addView(space());
        root.addView(chips); root.addView(space()); root.addView(privateSw); root.addView(dailySw);
        root.addView(space()); root.addView(set); root.addView(space()); root.addView(cancel);
        root.addView(space()); root.addView(perm); root.addView(space()); root.addView(status);
        scroll.addView(root); setContentView(scroll);
        refreshStatus();
        set.setOnClickListener(v->{
            String title=titleIn.getText().toString().trim();
            String mins=minIn.getText().toString().trim();
            if(title.isEmpty()){ toast("Pehle likho kya yaad dilana hai"); return; }
            int m; try{ m=Integer.parseInt(mins); }catch(Exception e){ toast("Minute sahi likho, e.g. 10"); return; }
            if(m<=0){ toast("Minute 1 ya usse zyada rakho"); return; }
            long due=System.currentTimeMillis()+m*60L*1000;
            getSharedPreferences(AlarmHelper.PREFS,MODE_PRIVATE).edit()
                .putString("title",title).putBoolean("private",privateSw.isChecked())
                .putBoolean("daily",dailySw.isChecked()).putLong("dueAt",due)
                .putBoolean("pending",true).apply();
            AlarmHelper.schedule(this,due);
            toast("✅ Lag gaya! Background me daal do");
            refreshStatus();
            if(Build.VERSION.SDK_INT>=31){
                AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
                if(!am.canScheduleExactAlarms()) openExactSettings();
            }
        });
        cancel.setOnClickListener(v->{
            AlarmHelper.cancel(this);
            getSharedPreferences(AlarmHelper.PREFS,MODE_PRIVATE).edit().putBoolean("pending",false).apply();
            toast("Reminder cancel ho gaya"); refreshStatus();
        });
        perm.setOnClickListener(v->openExactSettings());
    }
    EditText input(String hint){
        EditText e=new EditText(this); e.setHint(hint); e.setTextSize(18);
        e.setTextColor(Color.WHITE); e.setHintTextColor(Color.parseColor("#9A92C8"));
        e.setPadding(40,36,40,36);
        GradientDrawable d=new GradientDrawable(); d.setColor(Color.parseColor("#1B123D"));
        d.setCornerRadius(44); d.setStroke(2,Color.parseColor("#4A3A8F"));
        e.setBackground(d);
        return e;
    }
    Switch sw(String t){
        Switch s=new Switch(this); s.setText(t); s.setTextSize(17); s.setTextColor(Color.WHITE);
        s.setPadding(10,26,10,26); return s;
    }
    Button btn(String t,String color,int tc){
        Button b=new Button(this); b.setText(t); b.setTextSize(19); b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(tc);
        GradientDrawable d=new GradientDrawable(); d.setColor(Color.parseColor(color)); d.setCornerRadius(60);
        b.setBackground(d);
        b.setLayoutParams(new LinearLayout.LayoutParams(-1,150));
        return b;
    }
    View space(){ View v=new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(-1,34)); return v; }
    void toast(String t){ Toast.makeText(this,t,Toast.LENGTH_LONG).show(); }
    void refreshStatus(){
        SharedPreferences p=getSharedPreferences(AlarmHelper.PREFS,MODE_PRIVATE);
        if(p.getBoolean("pending",false)){
            long due=p.getLong("dueAt",0);
            String when=new SimpleDateFormat("hh:mm a",Locale.ENGLISH).format(new Date(due));
            status.setText("⏰ "+when+" baje bolega");
        } else status.setText("");
    }
    void openExactSettings(){
        if(Build.VERSION.SDK_INT>=31){
            try{
                Intent i=new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:"+getPackageName()));
                startActivity(i);
            }catch(Exception e){ toast("Settings > Apps > Bol Alarm > Alarms & reminders me allow karo"); }
        } else toast("Is Android version me exact alarm permission automatic hai");
    }
    protected void onResume(){ super.onResume(); if(status!=null) refreshStatus(); }
}
