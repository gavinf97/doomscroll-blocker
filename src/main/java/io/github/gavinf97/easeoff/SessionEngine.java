package io.github.gavinf97.easeoff;

import java.util.HashMap;
import java.util.Map;

/** All timing rules. Plain Java so it can be tested without a phone. Times are milliseconds. */
final class SessionEngine {
    static final long REPEAT = 60_000;          // nag again every minute
    static final long NEW_SESSION = 5 * 60_000; // away this long: timer starts afresh
    static final long REGATE = 30_000;          // away this long: pause screen shows again

    static final class Rule {
        final String pkg;
        String name;
        boolean enabled = true;
        boolean pause;
        int limitMin;

        Rule(String pkg, String name, boolean pause, int limitMin) {
            this.pkg = pkg;
            this.name = name;
            this.pause = pause;
            this.limitMin = limitMin;
        }
    }

    interface Host {
        void showPause(Rule r);
        void showReminder(Rule r, int minutes, int count);
        void hidePrompt();
        void opened(Rule r);
        void used(Rule r, long ms);
    }

    private static final class State {
        long active, nextAt, leftAt;
        boolean seen, passed;
        int reminders;
    }

    private final Host host;
    private final Map<String, State> states = new HashMap<>();
    private Rule current;
    private long last;
    private boolean prompt;

    SessionEngine(Host host) {
        this.host = host;
    }

    boolean watching() {
        return current != null;
    }

    boolean promptUp() {
        return prompt;
    }

    /** r is the watched app now on screen, or null when something else is. */
    void enter(Rule r, long now) {
        String a = current == null ? null : current.pkg;
        String b = r == null ? null : r.pkg;
        if (a == null ? b == null : a.equals(b)) return;

        if (current != null) {
            tick(now, false);
            states.get(a).leftAt = now;
            if (prompt) host.hidePrompt();
            prompt = false;
        }
        current = r;
        last = now;
        if (r == null) return;

        State s = states.get(b);
        if (s == null) {
            s = new State();
            states.put(b, s);
        }
        long away = now - s.leftAt;
        if (!s.seen || away >= NEW_SESSION) {
            s.active = 0;
            s.nextAt = 0;
            s.reminders = 0;
            s.passed = false;
            host.opened(r);
        } else if (away >= REGATE) {
            s.passed = false;
        }
        s.seen = true;
        if (r.pause && !s.passed) {
            prompt = true;
            host.showPause(r);
        }
    }

    void tick(long now) {
        tick(now, true);
    }

    private void tick(long now, boolean mayPrompt) {
        long d = now - last;
        last = now;
        if (current == null || prompt || d <= 0) return;
        State s = states.get(current.pkg);
        s.active += d;
        host.used(current, d);
        if (mayPrompt && s.active >= current.limitMin * 60_000L && s.active >= s.nextAt) {
            s.nextAt = s.active + REPEAT;
            s.reminders++;
            prompt = true;
            host.showReminder(current, (int) (s.active / 60_000), s.reminders);
        }
    }

    /** The user chose to carry on, from either screen. */
    void carryOn(long now) {
        if (current == null || !prompt) return;
        states.get(current.pkg).passed = true;
        prompt = false;
        last = now;
        host.hidePrompt();
    }
}
