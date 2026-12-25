package io.github.gavinf97.easeoff;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

/** Notices which app is on screen and runs the timers. Never reads screen contents. */
public final class WatchService extends AccessibilityService
        implements SessionEngine.Host, Prompt.Actions {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, Boolean> activities = new HashMap<>();
    private final Map<String, Long> unsaved = new HashMap<>();
    private SessionEngine engine;
    private Store store;
    private Prompt prompt;
    private String front;        // watched package on screen, or null
    private String ignoring;     // package we've just left; its last events are stale
    private long ignoreUntil, leftAt;
    private boolean screenOn = true, registered;

    private final Runnable ticker = new Runnable() {
        public void run() {
            handler.removeCallbacks(this);
            refresh();
            engine.tick(now());
            if (engine.watching()) handler.postDelayed(this, 1000);
            else flush();
        }
    };

    private final BroadcastReceiver screen = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_SCREEN_OFF.equals(i.getAction())) {
                screenOn = false;
            } else {
                KeyguardManager k = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
                if (Intent.ACTION_SCREEN_ON.equals(i.getAction()) && k.isKeyguardLocked()) return;
                screenOn = true;
            }
            ticker.run();
        }
    };

    private final AudioManager.OnAudioFocusChangeListener focus =
            new AudioManager.OnAudioFocusChangeListener() {
                public void onAudioFocusChange(int change) { }
            };

    static boolean enabled(Context c) {
        String on = Settings.Secure.getString(c.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (on == null) return false;
        ComponentName me = new ComponentName(c, WatchService.class);
        for (String s : on.split(":")) if (me.equals(ComponentName.unflattenFromString(s))) return true;
        return false;
    }

    private static long now() {
        return SystemClock.elapsedRealtime();
    }

    @Override
    protected void onServiceConnected() {
        store = Store.get(this);
        prompt = new Prompt(this);
        engine = new SessionEngine(this);
        if (!registered) {
            IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            f.addAction(Intent.ACTION_SCREEN_ON);
            f.addAction(Intent.ACTION_USER_PRESENT);
            registerReceiver(screen, f);
            registered = true;
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (engine == null || e.getPackageName() == null) return;
        String pkg = e.getPackageName().toString();
        boolean watched = store.find(pkg) != null;

        if (watched && pkg.equals(ignoring) && now() < ignoreUntil) return;

        if (e.getEventType() == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            // Scrolling proves the app is in front, in case its window event was missed.
            if (watched && front == null && now() - leftAt > 2000) setFront(pkg);
            return;
        }
        if (watched) setFront(pkg);
        else if (isActivity(pkg, e.getClassName())) setFront(null);
        // Anything else is a keyboard, notification shade or volume panel: still in the app.
    }

    private boolean isActivity(String pkg, CharSequence cls) {
        if (cls == null) return false;
        String key = pkg + "/" + cls;
        Boolean known = activities.get(key);
        if (known == null) {
            try {
                getPackageManager().getActivityInfo(new ComponentName(pkg, cls.toString()), 0);
                known = true;
            } catch (PackageManager.NameNotFoundException x) {
                known = false;
            }
            activities.put(key, known);
        }
        return known;
    }

    private void setFront(String pkg) {
        if (pkg == null ? front == null : pkg.equals(front)) return;
        front = pkg;
        if (pkg == null) leftAt = now();
        ticker.run();
    }

    private void refresh() {
        SessionEngine.Rule r = front == null || !screenOn ? null : store.find(front);
        engine.enter(r != null && r.enabled ? r : null, now());
    }

    // ---- What the engine asks for ----

    @Override
    public void showPause(SessionEngine.Rule r) {
        hush();
        prompt.pause(r, store.today("opens." + r.pkg), joke(r, true, 0),
                Jokes.read(store), Moves.next(store), this);
    }

    @Override
    public void showReminder(SessionEngine.Rule r, int minutes, int count) {
        hush();
        Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null) v.vibrate(60);
        prompt.remind(r, minutes, count, joke(r, false, minutes),
                Jokes.read(store), Moves.next(store), this);
    }

    private String joke(SessionEngine.Rule r, boolean opening, int minutes) {
        return Jokes.line(store, r, opening, minutes, Calendar.getInstance().get(Calendar.YEAR));
    }

    @Override
    public void hidePrompt() {
        prompt.hide();
        ((AudioManager) getSystemService(AUDIO_SERVICE)).abandonAudioFocus(focus);
    }

    /** Pauses the video behind the pop-up. */
    private void hush() {
        ((AudioManager) getSystemService(AUDIO_SERVICE)).requestAudioFocus(focus,
                AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
    }

    @Override
    public void opened(SessionEngine.Rule r) {
        store.addToday("opens." + r.pkg, 1);
    }

    @Override
    public void used(SessionEngine.Rule r, long ms) {
        Long had = unsaved.get(r.pkg);
        long total = (had == null ? 0 : had) + ms;
        unsaved.put(r.pkg, total);
        if (total >= 15_000) flush();
    }

    private void flush() {
        for (Map.Entry<String, Long> e : unsaved.entrySet()) {
            store.addToday("used." + e.getKey(), e.getValue());
        }
        unsaved.clear();
    }

    // ---- What the user taps ----

    @Override
    public void carryOn() {
        engine.carryOn(now());
    }

    @Override
    public void leave() {
        walkAway();
        performGlobalAction(GLOBAL_ACTION_HOME);
    }

    @Override
    public void read() {
        walkAway();
        // Home first, so Back from Kindle doesn't land in the feed.
        performGlobalAction(GLOBAL_ACTION_HOME);
        Intent i = getPackageManager().getLaunchIntentForPackage(Store.KINDLE);
        if (i == null) {
            i = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + Store.KINDLE));
        }
        launch(i);
    }

    private void launch(Intent i) {
        final Intent open = i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        handler.postDelayed(new Runnable() {
            public void run() {
                try {
                    startActivity(open);
                } catch (ActivityNotFoundException x) {
                    // Nothing can open it: the home screen will do.
                }
            }
        }, 350);
    }

    @Override
    public void move(final String move) {
        walkAway();
        performGlobalAction(GLOBAL_ACTION_HOME);
        Intent health = getPackageManager().getLaunchIntentForPackage(Store.HEALTH);
        if (health != null) {
            launch(health);
            return;
        }
        handler.postDelayed(new Runnable() {
            public void run() {
                if (front == null) prompt.move(move, WatchService.this);
            }
        }, 450);
    }

    @Override
    public String anotherMove() {
        return Moves.next(store);
    }

    private void walkAway() {
        if (front == null) return;
        store.addToday("walked", 1);
        ignoring = front;
        ignoreUntil = now() + 1000;
        setFront(null);
    }

    @Override
    public void onInterrupt() { }

    @Override
    public boolean onUnbind(Intent i) {
        stop();
        return super.onUnbind(i);
    }

    @Override
    public void onDestroy() {
        stop();
        super.onDestroy();
    }

    private void stop() {
        handler.removeCallbacksAndMessages(null);
        if (engine != null) flush();
        if (prompt != null) prompt.removeNow();
        if (registered) unregisterReceiver(screen);
        registered = false;
        engine = null;
    }
}
