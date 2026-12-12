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
import android.speech.RecognizerIntent;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
public class MainActivity extends Activity {
    LinearLayout permBox, listBox;
    TextView clock, dateLine;
    Handler handler = new Handler(Looper.getMainLooper());
    static final int BG = 0xFF0B0B10, CARD = 0xFF1C1C26, MUT = 0xFF9A9AA8, ACC = 0xFFFF4D8D, YEL = 0xFFFFCF3F;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        AlarmHelper.ensureChannel(this);
        if (Build.VERSION.SDK_INT >= 33
            && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);

        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(BG);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 70, 48, 260);

        TextView title = tv("⏰ Alarm", 20, MUT, true);
        clock = tv("", 72, Color.WHITE, true);
        dateLine = tv("", 16, MUT, false);
        permBox = new LinearLayout(this); permBox.setOrientation(LinearLayout.VERTICAL);
        listBox = new LinearLayout(this); listBox.setOrientation(LinearLayout.VERTICAL);
        Button test = btn("▶ Test — 10 second me bolega", "#2A2A35", YEL);
        test.setTextSize(16);
        test.setOnClickListener(v -> {
            AlarmStore.Alarm a = new AlarmStore.Alarm();
            a.id = System.currentTimeMillis(); a.title = "Test";
            Calendar c = Calendar.getInstance(); c.add(Calendar.SECOND, 10);
            a.hour = c.get(Calendar.HOUR_OF_DAY); a.minute = c.get(Calendar.MINUTE);
            a.dueAt = c.getTimeInMillis(); a.enabled = true;
            AlarmStore.update(this, a); AlarmHelper.schedule(this, a);
            toast("Test lag gaya — app background me daal do");
            refresh();
        });

        Button mic = btn("🎤 Bolkar lagao", "#FF4D8D", Color.WHITE);
        mic.setTextSize(19);
        mic.setOnClickListener(v -> startMic());
        root.addView(title); root.addView(clock); root.addView(dateLine);
        root.addView(space(36)); root.addView(permBox); root.addView(listBox);
        root.addView(space(30)); root.addView(mic); root.addView(space(20)); root.addView(test);
        scroll.addView(root); frame.addView(scroll);

        Button plus = new Button(this);
        plus.setText("+"); plus.setTextSize(40); plus.setTypeface(Typeface.DEFAULT_BOLD);
        plus.setTextColor(Color.WHITE);
        GradientDrawable pd = new GradientDrawable(); pd.setShape(GradientDrawable.OVAL);
        pd.setColor(ACC); plus.setBackground(pd);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(190, 190);
        lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL; lp.bottomMargin = 60;
        plus.setLayoutParams(lp);
        plus.setOnClickListener(v -> editDialog(null));
        frame.addView(plus);
        setContentView(frame);
        tickClock();
    }

    void tickClock() {
        Date now = new Date();
        clock.setText(new SimpleDateFormat("h:mm", Locale.ENGLISH).format(now)
            + " " + new SimpleDateFormat("a", Locale.ENGLISH).format(now));
        dateLine.setText(new SimpleDateFormat("EEEE, d MMM", Locale.ENGLISH).format(now));
        handler.postDelayed(this::tickClock, 1000);
    }
    protected void onResume() { super.onResume(); refresh(); }
    protected void onDestroy() { handler.removeCallbacksAndMessages(null); super.onDestroy(); }

    void refresh() { buildPermCard(); buildList(); }

    // ---------- Permission card ----------
    void buildPermCard() {
        permBox.removeAllViews();
        List<String[]> missing = new ArrayList<>(); // {label, action}
        if (Build.VERSION.SDK_INT >= 33
            && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            missing.add(new String[]{"🔔 Notification allow karo", "notif"});
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms())
            missing.add(new String[]{"⏰ Exact alarm allow karo", "exact"});
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 34 && !nm.canUseFullScreenIntent())
            missing.add(new String[]{"📱 Lock screen par dikhana allow karo", "full"});
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (!pm.isIgnoringBatteryOptimizations(getPackageName()))
            missing.add(new String[]{"🔋 Battery restriction hatao", "battery"});
        if (missing.isEmpty()) return;
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(40, 36, 40, 36);
        card.setBackground(round(0xFF33260A, 40));
        card.addView(tv("⚠️ Alarm bajne ke liye ye allow karo:", 17, YEL, true));
        for (String[] m : missing) {
            card.addView(space(20));
            Button b = btn(m[0], "#FFCF3F", Color.BLACK); b.setTextSize(16);
            b.setOnClickListener(v -> openPerm(m[1]));
            card.addView(b);
        }
        permBox.addView(card); permBox.addView(space(36));
    }
    void openPerm(String what) {
        try {
            switch (what) {
                case "notif":
                    if (Build.VERSION.SDK_INT >= 33)
                        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
                    break;
                case "exact":
                    startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName())));
                    break;
                case "full":
                    if (Build.VERSION.SDK_INT >= 34)
                        startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                            Uri.parse("package:" + getPackageName())));
                    break;
                case "battery":
                    startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:" + getPackageName())));
                    break;
            }
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())));
            } catch (Exception ignored) {}
        }
    }

    // ---------- Alarm list ----------
    void buildList() {
        listBox.removeAllViews();
        List<AlarmStore.Alarm> alarms = AlarmStore.load(this);
        if (alarms.isEmpty()) {
            TextView e = tv("Koi alarm nahi hai\nNeeche + dabakar lagao", 18, MUT, false);
            e.setGravity(Gravity.CENTER); e.setPadding(0, 60, 0, 60);
            listBox.addView(e); return;
        }
        for (AlarmStore.Alarm a : alarms) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(44, 36, 44, 36);
            row.setBackground(round(CARD, 44));
            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            left.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            TextView t = tv(a.timeText(), 42, a.enabled ? Color.WHITE : MUT, true);
            String sub = (a.priv ? "🔒 Private" : a.title) + (a.daily ? "  ·  🔁 Roz" : "");
            left.addView(t); left.addView(tv(sub, 16, MUT, false));
            Switch sw = new Switch(this);
            sw.setChecked(a.enabled);
            sw.setOnCheckedChangeListener((v, on) -> {
                a.enabled = on; a.dueAt = 0;
                AlarmStore.update(this, a);
                if (on) { AlarmHelper.schedule(this, a); toast("⏰ " + a.timeText() + " par bolega"); }
                else AlarmHelper.cancel(this, a.id);
                refresh();
            });
            row.addView(left); row.addView(sw);
            row.setOnClickListener(v -> editDialog(a));
            listBox.addView(row); listBox.addView(space(24));
        }
    }

    // ---------- Add / edit ----------
    void editDialog(AlarmStore.Alarm existing) { editDialog(existing, null); }
    void editDialog(AlarmStore.Alarm existing, String prefill) {
        boolean isNew = existing == null;
        AlarmStore.Alarm a = isNew ? new AlarmStore.Alarm() : existing;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 30, 48, 10);
        TimePicker picker = new TimePicker(this);
        Calendar c = Calendar.getInstance();
        if (isNew) c.add(Calendar.MINUTE, 10);
        picker.setHour(isNew ? c.get(Calendar.HOUR_OF_DAY) : a.hour);
        picker.setMinute(isNew ? c.get(Calendar.MINUTE) : a.minute);
        picker.setIs24HourView(false);
        LinearLayout chips = new LinearLayout(this); chips.setOrientation(LinearLayout.HORIZONTAL);
        for (int m : new int[]{1, 5, 10, 30}) {
            Button ch = btn(m + " min", "#2A2A35", Color.WHITE); ch.setTextSize(14);
            ch.setLayoutParams(new LinearLayout.LayoutParams(0, 105, 1));
            ch.setOnClickListener(v -> {
                Calendar cc = Calendar.getInstance(); cc.add(Calendar.MINUTE, m);
                picker.setHour(cc.get(Calendar.HOUR_OF_DAY)); picker.setMinute(cc.get(Calendar.MINUTE));
            });
            chips.addView(ch);
        }
        EditText label = new EditText(this);
        label.setHint("Kya yaad dilana hai?"); label.setTextSize(18);
        if (!isNew) label.setText(a.title); else if (prefill != null) label.setText(prefill);
        Switch priv = sw("🔒 Private"); priv.setChecked(!isNew && a.priv);
        Switch daily = sw("🔁 Roz"); daily.setChecked(!isNew && a.daily);
        box.addView(picker); box.addView(chips); box.addView(space(20));
        box.addView(label); box.addView(priv); box.addView(daily);
        AlertDialog.Builder b = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert);
        b.setTitle(isNew ? "Naya alarm" : "Alarm badlo");
        b.setView(box);
        b.setPositiveButton("⏰ Lagao", (d, w) -> {
            String t = label.getText().toString().trim();
            if (t.isEmpty()) t = "Reminder";
            if (isNew) a.id = System.currentTimeMillis();
            a.title = t; a.hour = picker.getHour(); a.minute = picker.getMinute();
            a.priv = priv.isChecked(); a.daily = daily.isChecked();
            a.enabled = true; a.dueAt = 0;
            AlarmStore.update(this, a); AlarmHelper.schedule(this, a);
            toast("✅ " + a.timeText() + " par bolega");
            refresh();
        });
        b.setNegativeButton("Cancel", null);
        if (!isNew) b.setNeutralButton("🗑 Delete", (d, w) -> {
            AlarmHelper.cancel(this, a.id);
            List<AlarmStore.Alarm> list = AlarmStore.load(this);
            list.removeIf(x -> x.id == a.id);
            AlarmStore.save(this, list);
            refresh();
        });
        b.show();
    }

    // ---------- Bolkar lagao (mic) ----------
    void startMic() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 20);
            toast("Mic allow karke phir dabao");
            return;
        }
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Bolo: 10 minute baad bazaar jana hai");
        try { startActivityForResult(i, 30); }
        catch (Exception e) { toast("Is phone me voice typing nahi mila"); }
    }
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != 30 || res != RESULT_OK || data == null) return;
        ArrayList<String> heard = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (heard == null || heard.isEmpty()) return;
        parseVoice(heard.get(0));
    }
    void parseVoice(String text) {
        String t = text.toLowerCase(Locale.ENGLISH).trim();
        Map<String,Integer> words = new HashMap<>();
        String[][] pairs = {{"ek","1"},{"do","2"},{"teen","3"},{"chaar","4"},{"char","4"},{"paanch","5"},{"panch","5"},
            {"chhe","6"},{"saat","7"},{"aath","8"},{"nau","9"},{"dus","10"},{"das","10"},{"gyarah","11"},{"barah","12"},
            {"pandrah","15"},{"bees","20"},{"bis","20"},{"pachis","25"},{"tees","30"},{"tis","30"},{"chalis","40"},
            {"pachaas","50"},{"saath","60"},{"एक","1"},{"दो","2"},{"तीन","3"},{"चार","4"},{"पांच","5"},{"पाँच","5"},
            {"छह","6"},{"सात","7"},{"आठ","8"},{"नौ","9"},{"दस","10"},{"पंद्रह","15"},{"बीस","20"},{"तीस","30"}};
        for (String[] pr : pairs) words.put(pr[0], Integer.parseInt(pr[1]));
        int minutes = -1; String label = t;
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("(\\d+|\\S+)\\s*(minute|min|मिनट|ghante|ghanta|घंटे|घंटा|hour|hours)").matcher(t);
        if (m.find()) {
            String num = m.group(1), unit = m.group(2);
            Integer n = num.matches("\\d+") ? Integer.parseInt(num) : words.get(num);
            if (n != null) {
                minutes = (unit.startsWith("ghant") || unit.startsWith("hour") || unit.startsWith("घंट")) ? n * 60 : n;
                label = (t.substring(0, m.start()) + " " + t.substring(m.end())).trim();
            }
        }
        label = label.replaceAll("\\b(baad|bad|alarm|lagao|laga|reminder|बाद|अलार्म|लगाओ)\\b", " ")
                     .replaceAll("\\s+", " ").trim();
        if (minutes > 0) {
            if (label.isEmpty()) label = "Reminder";
            final String fLabel = label; final int fMin = minutes;
            Calendar c = Calendar.getInstance(); c.add(Calendar.MINUTE, minutes);
            String when = new SimpleDateFormat("h:mm a", Locale.ENGLISH).format(c.getTime());
            new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("🎤 Ye suna maine")
                .setMessage("\"" + text + "\"\n\n⏰ " + minutes + " minute baad (" + when + ")\n📌 " + label)
                .setPositiveButton("✅ Lagao", (d, w) -> {
                    AlarmStore.Alarm a = new AlarmStore.Alarm();
                    a.id = System.currentTimeMillis(); a.title = fLabel;
                    Calendar cc = Calendar.getInstance(); cc.add(Calendar.MINUTE, fMin);
                    a.hour = cc.get(Calendar.HOUR_OF_DAY); a.minute = cc.get(Calendar.MINUTE);
                    a.dueAt = cc.getTimeInMillis(); a.enabled = true;
                    AlarmStore.update(this, a); AlarmHelper.schedule(this, a);
                    toast("✅ " + fMin + " minute baad: " + fLabel);
                    refresh();
                })
                .setNegativeButton("Cancel", null)
                .show();
        } else {
            toast("Time samajh nahi aaya — time chuno");
            editDialog(null, label.isEmpty() ? text : label);
        }
    }

    // ---------- helpers ----------
    TextView tv(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }
    Switch sw(String t) {
        Switch s = new Switch(this); s.setText(t); s.setTextSize(17); s.setTextColor(Color.WHITE);
        s.setPadding(10, 22, 10, 22); return s;
    }
    Button btn(String t, String color, int tc) {
        Button b = new Button(this); b.setText(t); b.setTextSize(17); b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(tc);
        b.setBackground(round(Color.parseColor(color), 60));
        b.setLayoutParams(new LinearLayout.LayoutParams(-1, 135));
        return b;
    }
    GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    View space(int h) { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(-1, h)); return v; }
    void toast(String t) { Toast.makeText(this, t, Toast.LENGTH_LONG).show(); }
}
