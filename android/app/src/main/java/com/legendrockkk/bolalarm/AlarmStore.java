package com.legendrockkk.bolalarm;
import android.content.*;
import org.json.*;
import java.util.*;
public class AlarmStore {
    public static final String PREFS = "bolalarm";
    public static class Alarm {
        public long id; public String title = ""; public int hour, minute;
        public boolean daily, priv, enabled = true; public long dueAt = 0;
        public long nextDue() {
            if (dueAt > 0) return dueAt;
            Calendar c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, hour); c.set(Calendar.MINUTE, minute);
            c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
            if (c.getTimeInMillis() <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1);
            return c.getTimeInMillis();
        }
        public String timeText() {
            int h = hour % 12; if (h == 0) h = 12;
            return String.format(Locale.ENGLISH, "%d:%02d %s", h, minute, hour < 12 ? "AM" : "PM");
        }
    }
    public static List<Alarm> load(Context ctx) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        List<Alarm> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(p.getString("alarms", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i); Alarm a = new Alarm();
                a.id = o.getLong("id"); a.title = o.optString("title", "");
                a.hour = o.optInt("hour"); a.minute = o.optInt("minute");
                a.daily = o.optBoolean("daily"); a.priv = o.optBoolean("priv");
                a.enabled = o.optBoolean("enabled", true); a.dueAt = o.optLong("dueAt", 0);
                out.add(a);
            }
        } catch (Exception ignored) {}
        if (out.isEmpty() && p.getBoolean("pending", false)) { // v1 migration
            long due = p.getLong("dueAt", 0);
            if (due > System.currentTimeMillis()) {
                Alarm a = new Alarm(); a.id = 1;
                a.title = p.getString("title", "Reminder");
                Calendar c = Calendar.getInstance(); c.setTimeInMillis(due);
                a.hour = c.get(Calendar.HOUR_OF_DAY); a.minute = c.get(Calendar.MINUTE);
                a.daily = p.getBoolean("daily", false); a.priv = p.getBoolean("private", false);
                a.dueAt = due; out.add(a); save(ctx, out);
                p.edit().putBoolean("pending", false).apply();
            }
        }
        Collections.sort(out, (x, y) -> {
            int t = (x.hour * 60 + x.minute) - (y.hour * 60 + y.minute);
            return t != 0 ? t : Long.compare(x.id, y.id);
        });
        return out;
    }
    public static void save(Context ctx, List<Alarm> list) {
        JSONArray arr = new JSONArray();
        for (Alarm a : list) {
            JSONObject o = new JSONObject();
            try {
                o.put("id", a.id); o.put("title", a.title); o.put("hour", a.hour);
                o.put("minute", a.minute); o.put("daily", a.daily); o.put("priv", a.priv);
                o.put("enabled", a.enabled); o.put("dueAt", a.dueAt);
            } catch (Exception ignored) {}
            arr.put(o);
        }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("alarms", arr.toString()).apply();
    }
    public static Alarm find(Context ctx, long id) {
        for (Alarm a : load(ctx)) if (a.id == id) return a;
        return null;
    }
    public static void update(Context ctx, Alarm a) {
        List<Alarm> list = load(ctx); boolean done = false;
        for (int i = 0; i < list.size(); i++) if (list.get(i).id == a.id) { list.set(i, a); done = true; }
        if (!done) list.add(a);
        save(ctx, list);
    }
}
