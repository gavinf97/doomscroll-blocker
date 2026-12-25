package io.github.gavinf97.easeoff;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private Ui ui;
    private Store store;
    private LinearLayout page;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this, false);
        store = Store.get(this);
        page = ui.box(true);
        ScrollView sv = new ScrollView(this);
        sv.setClipToPadding(false);
        sv.addView(page);
        fitBars(sv);
        setContentView(sv);
    }

    static void fitBars(View v) {
        v.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            public WindowInsets onApplyWindowInsets(View v, WindowInsets i) {
                v.setPadding(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(),
                        i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom());
                return i;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        draw();
    }

    private void draw() {
        page.removeAllViews();
        page.setPadding(ui.dp(20), ui.dp(28), ui.dp(20), ui.dp(32));
        boolean on = WatchService.enabled(this);

        LinearLayout head = ui.box(false);
        head.addView(ui.text("Ease Off", 32, ui.ink, true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView pill = ui.text(on ? "On" : "Off", 14, on ? ui.accent : ui.warn, true);
        pill.setBackground(ui.round(on ? ui.tint : ui.card, 16));
        pill.setPadding(ui.dp(14), ui.dp(6), ui.dp(14), ui.dp(6));
        head.addView(pill);
        page.addView(head);

        if (on) today();
        else setup();

        page.addView(ui.text("Your apps", 18, ui.ink, true), ui.wide(28));
        for (SessionEngine.Rule r : store.rules) page.addView(appCard(r), ui.wide(12));

        page.addView(ui.button("Add an app", ui.tint, ui.accent, new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, PickerActivity.class));
            }
        }), ui.wide(16));

        if (on) {
            TextView off = ui.text("Turn Ease Off on or off in Accessibility settings", 14, ui.soft, false);
            off.setGravity(Gravity.CENTER);
            off.setPadding(0, ui.dp(16), 0, ui.dp(16));
            off.setOnClickListener(openAccessibility());
            page.addView(off, ui.wide(8));
        }
    }

    private void today() {
        long ms = 0;
        for (SessionEngine.Rule r : store.rules) ms += store.today("used." + r.pkg);
        long walked = store.today("walked");
        LinearLayout box = ui.box(false);
        box.setBackground(ui.round(ui.card, 28));
        box.setPadding(ui.dp(22), ui.dp(20), ui.dp(22), ui.dp(20));
        box.addView(stat(time(ms), "scrolled today"), new LinearLayout.LayoutParams(0, -2, 1));
        box.addView(stat(String.valueOf(walked), walked == 1 ? "time you walked away" : "times you walked away"),
                new LinearLayout.LayoutParams(0, -2, 1));
        page.addView(box, ui.wide(20));
    }

    private View stat(String big, String small) {
        LinearLayout l = ui.box(true);
        l.addView(ui.text(big, 28, ui.accent, true));
        l.addView(ui.text(small, 14, ui.soft, false));
        return l;
    }

    private static String time(long ms) {
        long m = ms / 60_000;
        return m < 60 ? m + " min" : m / 60 + "h " + m % 60 + "m";
    }

    private void setup() {
        LinearLayout box = ui.box(true);
        box.setBackground(ui.round(ui.card, 28));
        box.setPadding(ui.dp(22), ui.dp(22), ui.dp(22), ui.dp(18));
        box.addView(ui.text("Two steps to switch it on", 20, ui.ink, true));
        box.addView(ui.text("1.  Open App info, tap the three dots at the top right, then "
                + "\"Allow restricted settings\". If that isn't there, do step 2 first: Android only "
                + "shows it after step 2 has been refused once.", 15, ui.soft, false), ui.wide(12));
        box.addView(ui.button("Open App info", ui.tint, ui.accent, new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName())));
            }
        }), ui.wide(12));
        box.addView(ui.text("2.  In Accessibility, open Installed apps, choose Ease Off and turn it on.",
                15, ui.soft, false), ui.wide(20));
        box.addView(ui.button("Open Accessibility", ui.accent, ui.onAccent, openAccessibility()), ui.wide(12));
        box.addView(ui.text("Ease Off only notices which app is open. It can't read your screen "
                + "and has no internet access.", 13, ui.soft, false), ui.wide(16));
        page.addView(box, ui.wide(20));
    }

    private View.OnClickListener openAccessibility() {
        return new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        };
    }

    private Switch toggle(boolean on, String label) {
        Switch s = new Switch(this);
        int[][] st = {{android.R.attr.state_checked}, {}};
        s.setThumbTintList(new ColorStateList(st, new int[]{ui.accent, ui.soft}));
        s.setTrackTintList(new ColorStateList(st, new int[]{ui.accent, ui.soft}));
        s.setChecked(on);
        s.setContentDescription(label);
        s.setMinHeight(ui.dp(48));
        return s;
    }

    private View appCard(final SessionEngine.Rule r) {
        LinearLayout box = ui.box(true);
        box.setBackground(ui.round(ui.card, 28));
        box.setPadding(ui.dp(18), ui.dp(12), ui.dp(18), ui.dp(12));

        LinearLayout top = ui.box(false);
        ImageView iv = new ImageView(this);
        Drawable icon = Ui.icon(this, r.pkg);
        if (icon != null) iv.setImageDrawable(icon);
        else iv.setBackground(ui.round(ui.line, 12));
        top.addView(iv, new LinearLayout.LayoutParams(ui.dp(40), ui.dp(40)));
        LinearLayout names = ui.box(true);
        names.setPadding(ui.dp(14), 0, ui.dp(8), 0);
        names.addView(ui.text(r.name, 17, ui.ink, true));
        names.addView(ui.text(icon == null ? "Not installed" : time(store.today("used." + r.pkg)) + " today",
                14, ui.soft, false));
        top.addView(names, new LinearLayout.LayoutParams(0, -2, 1));
        Switch sw = toggle(r.enabled, r.name);
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton v, boolean on) {
                r.enabled = on;
                store.save();
                redraw();
            }
        });
        top.addView(sw);
        box.addView(top);
        if (!r.enabled) return box;

        View rule = new View(this);
        rule.setBackgroundColor(ui.line);
        LinearLayout.LayoutParams rl = ui.lp(-1, Math.max(1, ui.dp(1)), 0, 10);
        rl.bottomMargin = ui.dp(4);
        box.addView(rule, rl);

        LinearLayout pause = ui.box(false);
        pause.addView(ui.text("10-second pause on opening", 15, ui.ink, false),
                new LinearLayout.LayoutParams(0, -2, 1));
        Switch ps = toggle(r.pause, "10-second pause on opening " + r.name);
        ps.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton v, boolean on) {
                r.pause = on;
                store.save();
            }
        });
        pause.addView(ps);
        box.addView(pause);

        LinearLayout limit = ui.box(false);
        limit.addView(ui.text("Tell me to get off after", 15, ui.ink, false),
                new LinearLayout.LayoutParams(0, -2, 1));
        final TextView val = ui.text(r.limitMin + " min", 15, ui.ink, true);
        val.setGravity(Gravity.CENTER);
        limit.addView(step("−", "Less time", r, -1, val));
        limit.addView(val, new LinearLayout.LayoutParams(ui.dp(62), -2));
        limit.addView(step("+", "More time", r, 1, val));
        box.addView(limit, ui.wide(4));

        if (!Store.builtIn(r.pkg)) {
            TextView rm = ui.text("Remove", 14, ui.warn, true);
            rm.setPadding(0, ui.dp(14), ui.dp(20), ui.dp(10));
            rm.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    new AlertDialog.Builder(MainActivity.this)
                            .setMessage("Stop watching " + r.name + "?")
                            .setNegativeButton("Keep", null)
                            .setPositiveButton("Remove", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface d, int w) {
                                    store.remove(r);
                                    redraw();
                                }
                            }).show();
                }
            });
            box.addView(rm, new LinearLayout.LayoutParams(-2, -2));
        }
        return box;
    }

    private View step(String s, String label, final SessionEngine.Rule r, final int by, final TextView val) {
        TextView t = ui.text(s, 20, ui.accent, true);
        t.setGravity(Gravity.CENTER);
        t.setContentDescription(label);
        t.setBackground(ui.press(ui.tint, 24));
        t.setLayoutParams(new LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)));
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                r.limitMin = Math.max(1, Math.min(60, r.limitMin + by));
                val.setText(r.limitMin + " min");
                store.save();
            }
        });
        return t;
    }

    private void redraw() {
        page.post(new Runnable() {
            public void run() { draw(); }
        });
    }
}
