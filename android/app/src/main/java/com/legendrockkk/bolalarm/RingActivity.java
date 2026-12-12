package com.legendrockkk.bolalarm;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
public class RingActivity extends Activity {
    long id = -1;
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        if (Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true); }
        id = getIntent().getLongExtra("id", -1);
        AlarmStore.Alarm a = AlarmStore.find(this, id);
        boolean priv = a != null && a.priv;
        String title = a != null ? a.title : "Reminder";
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(56, 56, 56, 56);
        root.setBackgroundColor(Color.parseColor("#0B0B10"));
        TextView bell = new TextView(this); bell.setText("🔔"); bell.setTextSize(64); bell.setGravity(Gravity.CENTER);
        TextView time = new TextView(this);
        time.setText(new SimpleDateFormat("h:mm a", Locale.ENGLISH).format(new Date()));
        time.setTextSize(56); time.setTypeface(Typeface.DEFAULT_BOLD);
        time.setTextColor(Color.WHITE); time.setGravity(Gravity.CENTER);
        TextView big = new TextView(this);
        big.setText(priv ? "🔒 Private reminder" : title);
        big.setTextSize(34); big.setTypeface(Typeface.DEFAULT_BOLD);
        big.setTextColor(Color.parseColor("#FFCF3F")); big.setGravity(Gravity.CENTER);
        Button done = btn("✅ Haan, ho gaya", "#00D9A5", Color.BLACK);
        Button snooze = btn("😴 5 min snooze", "#2A2A35", Color.WHITE);
        root.addView(bell); root.addView(time); root.addView(big);
        root.addView(space()); root.addView(done); root.addView(space()); root.addView(snooze);
        setContentView(root);
        android.animation.ObjectAnimator sx = android.animation.ObjectAnimator.ofFloat(bell, "scaleX", 1f, 1.15f, 1f);
        android.animation.ObjectAnimator sy = android.animation.ObjectAnimator.ofFloat(bell, "scaleY", 1f, 1.15f, 1f);
        sx.setDuration(900); sy.setDuration(900);
        sx.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        sy.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        sx.start(); sy.start();
        done.setOnClickListener(v -> {
            AlarmHelper.finish(this, id, false);
            stopService(new Intent(this, RingService.class));
            Toast.makeText(this, "✅ Ho gaya!", Toast.LENGTH_SHORT).show();
            finish();
        });
        snooze.setOnClickListener(v -> {
            AlarmHelper.finish(this, id, true);
            stopService(new Intent(this, RingService.class));
            Toast.makeText(this, "😴 5 min baad phir bolega", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
    Button btn(String t, String color, int tc) {
        Button b = new Button(this); b.setText(t); b.setTextSize(21); b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(tc);
        GradientDrawable d = new GradientDrawable(); d.setColor(Color.parseColor(color)); d.setCornerRadius(60);
        b.setBackground(d);
        b.setLayoutParams(new LinearLayout.LayoutParams(-1, 170));
        return b;
    }
    View space() { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(-1, 40)); return v; }
    public void onBackPressed() { /* sirf Done/Snooze se band */ }
}
