package io.github.gavinf97.easeoff;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Settings and today's numbers, kept only on this phone. */
final class Store {
    static final String CHROME = "com.android.chrome";
    static final String YOUTUBE = "com.google.android.youtube";
    static final String INSTAGRAM = "com.instagram.android";
    static final String FACEBOOK = "com.facebook.katana";
    /** Google Health: the Fitbit app was renamed in 2026 and kept its package name. */
    static final String HEALTH = "com.fitbit.FitbitMobile";
    static final String KINDLE = "com.amazon.kindle";

    private static Store instance;
    private final SharedPreferences p;
    final List<SessionEngine.Rule> rules = new ArrayList<>();

    static synchronized Store get(Context c) {
        if (instance == null) instance = new Store(c.getApplicationContext());
        return instance;
    }

    private Store(Context c) {
        p = c.getSharedPreferences("easeoff", Context.MODE_PRIVATE);
        String saved = p.getString("rules", null);
        if (saved != null) {
            try {
                JSONArray a = new JSONArray(saved);
                for (int i = 0; i < a.length(); i++) {
                    JSONObject o = a.getJSONObject(i);
                    SessionEngine.Rule r = new SessionEngine.Rule(o.getString("pkg"),
                            o.getString("name"), o.getBoolean("pause"), o.getInt("limit"));
                    r.enabled = o.getBoolean("on");
                    rules.add(r);
                }
            } catch (JSONException e) {
                rules.clear();
            }
        }
        if (rules.isEmpty()) {
            rules.add(new SessionEngine.Rule(YOUTUBE, "YouTube", false, 5));
            rules.add(new SessionEngine.Rule(CHROME, "Chrome", false, 5));
            rules.add(new SessionEngine.Rule(INSTAGRAM, "Instagram", true, 3));
            rules.add(new SessionEngine.Rule(FACEBOOK, "Facebook", true, 3));
        }
    }

    static boolean builtIn(String pkg) {
        return pkg.equals(CHROME) || pkg.equals(YOUTUBE)
                || pkg.equals(INSTAGRAM) || pkg.equals(FACEBOOK);
    }

    SessionEngine.Rule find(String pkg) {
        for (SessionEngine.Rule r : rules) if (r.pkg.equals(pkg)) return r;
        return null;
    }

    void add(String pkg, String name) {
        if (find(pkg) == null) rules.add(new SessionEngine.Rule(pkg, name, true, 3));
        save();
    }

    void remove(SessionEngine.Rule r) {
        r.enabled = false;
        rules.remove(r);
        save();
    }

    void save() {
        JSONArray a = new JSONArray();
        try {
            for (SessionEngine.Rule r : rules) {
                a.put(new JSONObject().put("pkg", r.pkg).put("name", r.name)
                        .put("pause", r.pause).put("limit", r.limitMin).put("on", r.enabled));
            }
        } catch (JSONException e) {
            return;
        }
        p.edit().putString("rules", a.toString()).apply();
    }

    private void rollDay() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        if (today.equals(p.getString("day", ""))) return;
        SharedPreferences.Editor e = p.edit().putString("day", today);
        for (String k : p.getAll().keySet()) if (k.startsWith("today.")) e.remove(k);
        e.apply();
    }

    long today(String key) {
        rollDay();
        return p.getLong("today." + key, 0);
    }

    void addToday(String key, long n) {
        rollDay();
        p.edit().putLong("today." + key, p.getLong("today." + key, 0) + n).apply();
    }

    String text(String key) {
        return p.getString(key, "");
    }

    void text(String key, String value) {
        p.edit().putString(key, value).apply();
    }
}
