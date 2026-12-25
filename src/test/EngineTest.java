package io.github.gavinf97.easeoff;

import java.util.ArrayList;
import java.util.List;

/** Run by build.sh. Drives the timing rules with a fake clock. */
public final class EngineTest implements SessionEngine.Host {
    final List<String> log = new ArrayList<>();
    final SessionEngine e = new SessionEngine(this);
    long t = 9_000_000, used;

    public void showPause(SessionEngine.Rule r) { log.add("pause"); }
    public void showReminder(SessionEngine.Rule r, int m, int n) { log.add("remind" + m + "#" + n); }
    public void hidePrompt() { log.add("hide"); }
    public void opened(SessionEngine.Rule r) { }
    public void used(SessionEngine.Rule r, long ms) { used += ms; }

    void run(int sec) { for (int i = 0; i < sec; i++) { t += 1000; e.tick(t); } }
    void expect(String what, String want) {
        String got = log.toString();
        if (!got.equals(want)) throw new AssertionError(what + ": wanted " + want + " got " + got);
        log.clear();
        System.out.println("ok  " + what);
    }

    public static void main(String[] a) {
        SessionEngine.Rule yt = new SessionEngine.Rule("yt", "YouTube", false, 5);
        SessionEngine.Rule ig = new SessionEngine.Rule("ig", "Instagram", true, 3);

        EngineTest x = new EngineTest();
        x.e.enter(yt, x.t); x.run(299); x.expect("YouTube quiet before 5 min", "[]");
        x.run(1); x.expect("YouTube prompt at 5 min", "[remind5#1]");
        x.run(30); x.e.carryOn(x.t); x.run(59); x.expect("quiet for the next 59 s", "[hide]");
        x.run(1); x.expect("again a minute later", "[remind6#2]");
        x.e.carryOn(x.t); x.run(60); x.expect("and every minute after", "[hide, remind7#3]");
        x.e.enter(null, x.t); x.expect("leaving clears the prompt", "[hide]");
        x.t += 60_000; x.e.enter(yt, x.t); x.run(60); x.expect("a short break doesn't reset", "[remind8#4]");
        x.e.enter(null, x.t); x.t += 300_000; x.log.clear();
        x.e.enter(yt, x.t); x.run(299); x.expect("5 min away starts afresh", "[]");

        x = new EngineTest();
        x.e.enter(ig, x.t); x.expect("Instagram pauses on opening", "[pause]");
        x.run(20); if (x.used != 0) throw new AssertionError("pause counted as use");
        x.e.carryOn(x.t); x.run(179); x.expect("Instagram quiet before 3 min", "[hide]");
        x.run(1); x.expect("Instagram prompt at 3 min", "[remind3#1]");
        x.e.carryOn(x.t); x.e.enter(null, x.t); x.t += 10_000; x.e.enter(ig, x.t);
        x.expect("10 s away: no second pause", "[hide]");
        x.e.enter(null, x.t); x.t += 31_000; x.e.enter(ig, x.t);
        x.expect("30 s away: pauses again", "[pause]");
        x.e.enter(null, x.t); x.t += 2_000; x.e.enter(ig, x.t);
        x.expect("backing out never skips the pause", "[hide, pause]");

        for (String[] set : new String[][]{Jokes.OPEN_ANY, Jokes.OPEN_INSTAGRAM, Jokes.OPEN_FACEBOOK,
                Jokes.OPEN_YOUTUBE, Jokes.OPEN_CHROME, Jokes.STAY_ANY, Jokes.STAY_YOUTUBE,
                Jokes.STAY_CHROME, Jokes.STAY_INSTAGRAM, Jokes.STAY_FACEBOOK, Jokes.READ}) {
            boolean opening = set[0].equals(Jokes.OPEN_ANY[0]) || set == Jokes.OPEN_INSTAGRAM
                    || set == Jokes.OPEN_FACEBOOK || set == Jokes.OPEN_YOUTUBE || set == Jokes.OPEN_CHROME;
            for (String s : set) {
                if (opening && s.contains("{min}")) throw new AssertionError("no minutes yet: " + s);
                if (Jokes.fill(s, "App", 1, 2027).contains("{")) throw new AssertionError(s);
            }
        }
        for (String m : Moves.ALL) if (Moves.name(m).isEmpty() || Moves.how(m).isEmpty()) throw new AssertionError(m);
        System.out.println("ok  jokes fill in cleanly");
    }
}
