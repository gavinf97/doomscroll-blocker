package io.github.gavinf97.easeoff;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** The two pop-ups: a full-screen pause when opening an app, and a "get off" card later. */
final class Prompt {
    static final int WAIT_SECONDS = 10;

    interface Actions {
        void leave();
        void read();
        void carryOn();
    }

    private final Context c;
    private final WindowManager wm;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private View shown;

    Prompt(Context c) {
        this.c = c;
        wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
    }

    void pause(SessionEngine.Rule r, long opens, String joke, String read, final Actions a) {
        final Ui ui = new Ui(c, true);
        Root root = new Root(c, a);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF17382D, 0xFF0B1210}));

        LinearLayout col = ui.box(true);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(ui.dp(28), ui.dp(64), ui.dp(28), ui.dp(44));

        final Ring ring = new Ring(ui);
        col.addView(ring, ui.lp(ui.dp(132), ui.dp(132), 0, 0));

        TextView title = ui.text("Do I have to?", 32, ui.ink, true);
        title.setGravity(Gravity.CENTER);
        col.addView(title, ui.wide(28));

        String count = opens > 1 ? "You've opened " + r.name + " " + opens + " times today."
                : "First time opening " + r.name + " today.";
        TextView sub = ui.text(count, 15, ui.soft, false);
        sub.setGravity(Gravity.CENTER);
        col.addView(sub, ui.wide(6));

        TextView j = ui.text(joke, 19, ui.ink, false);
        j.setGravity(Gravity.CENTER);
        col.addView(j, ui.wide(24));

        col.addView(new View(c), ui.lp(-1, ui.dp(12), 1, 0));

        TextView rd = ui.text(read, 14, ui.soft, false);
        rd.setGravity(Gravity.CENTER);
        col.addView(rd, ui.wide(24));
        col.addView(ui.button("Read on Kindle instead", ui.accent, ui.onAccent, new View.OnClickListener() {
            public void onClick(View v) { a.read(); }
        }), ui.wide(12));
        col.addView(ui.button("No, take me out", ui.tint, ui.ink, new View.OnClickListener() {
            public void onClick(View v) { a.leave(); }
        }), ui.wide(10));

        final TextView go = ui.button("", 0x00000000, ui.soft, null);
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { a.carryOn(); }
        });
        go.setEnabled(false);
        col.addView(go, ui.wide(6));

        ScrollView sv = new ScrollView(c);
        sv.setFillViewport(true);
        sv.addView(col, new FrameLayout.LayoutParams(-1, -2));
        root.addView(sv, new FrameLayout.LayoutParams(-1, -1));

        final long end = SystemClock.elapsedRealtime() + WAIT_SECONDS * 1000L;
        ring.end = end;
        show(root);
        handler.post(new Runnable() {
            public void run() {
                long left = end - SystemClock.elapsedRealtime();
                if (left <= 0) {
                    go.setEnabled(true);
                    go.setTextColor(ui.ink);
                    go.setText("Yes, I need it");
                    return;
                }
                go.setText("Think about it… " + (left + 999) / 1000);
                handler.postDelayed(this, 200);
            }
        });
    }

    void remind(SessionEngine.Rule r, int minutes, int count, String joke, String read, final Actions a) {
        Ui ui = new Ui(c, false);
        Root root = new Root(c, a);
        root.setBackgroundColor(0xB3000000);

        LinearLayout col = ui.box(true);
        col.setBackground(ui.round(ui.card, 32));
        col.setPadding(ui.dp(24), ui.dp(24), ui.dp(24), ui.dp(18));

        LinearLayout top = ui.box(false);
        Drawable icon = Ui.icon(c, r.pkg);
        if (icon != null) {
            ImageView iv = new ImageView(c);
            iv.setImageDrawable(icon);
            top.addView(iv, new LinearLayout.LayoutParams(ui.dp(40), ui.dp(40)));
        }
        TextView time = ui.text(minutes + " min on " + r.name, 15, count > 1 ? ui.warn : ui.soft, true);
        time.setPadding(ui.dp(icon == null ? 0 : 12), 0, 0, 0);
        top.addView(time, new LinearLayout.LayoutParams(0, -2, 1));
        col.addView(top);

        String[] titles = {"Time to get off", "Still here?", "Okay, off. Now.", "Seriously. Off."};
        col.addView(ui.text(titles[Math.min(count, titles.length) - 1], 28, ui.ink, true), ui.wide(18));
        col.addView(ui.text(joke, 18, ui.ink, false), ui.wide(8));
        col.addView(ui.text(read, 14, ui.soft, false), ui.wide(16));

        col.addView(ui.button("Close " + r.name, ui.accent, ui.onAccent, new View.OnClickListener() {
            public void onClick(View v) { a.leave(); }
        }), ui.wide(20));
        col.addView(ui.button("Read on Kindle instead", ui.tint, ui.ink, new View.OnClickListener() {
            public void onClick(View v) { a.read(); }
        }), ui.wide(10));
        col.addView(ui.button("1 more minute", 0x00000000, ui.soft, new View.OnClickListener() {
            public void onClick(View v) { a.carryOn(); }
        }), ui.wide(4));

        ScrollView sv = new ScrollView(c);
        sv.addView(col);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                Math.min(c.getResources().getDisplayMetrics().widthPixels - ui.dp(24), ui.dp(480)),
                -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = ui.dp(36);
        lp.topMargin = ui.dp(48);
        root.addView(sv, lp);
        show(root);
        sv.setTranslationY(ui.dp(60));
        sv.animate().translationY(0).setDuration(260).start();
    }

    private void show(View v) {
        removeNow();
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-1, -1,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                PixelFormat.TRANSLUCENT);
        lp.setTitle("Ease Off");
        // Newer APIs, called by reflection so the app builds against an old SDK:
        // draw under the status bar, navigation bar and camera cut-out.
        try {
            WindowManager.LayoutParams.class.getField("layoutInDisplayCutoutMode")
                    .setInt(lp, android.os.Build.VERSION.SDK_INT >= 30 ? 3 : 1);
        } catch (Exception ignored) {
            // Android 8: no cut-outs.
        }
        try {
            WindowManager.LayoutParams.class.getMethod("setFitInsetsTypes", int.class).invoke(lp, 0);
        } catch (Exception ignored) {
            // Before Android 11 the flags above are enough.
        }
        v.setAlpha(0);
        wm.addView(v, lp);
        shown = v;
        v.animate().alpha(1).setDuration(160).start();
    }

    void hide() {
        final View v = shown;
        shown = null;
        handler.removeCallbacksAndMessages(null);
        if (v == null) return;
        // Stay up briefly so the feed doesn't flash while the home screen appears.
        v.animate().alpha(0).setStartDelay(150).setDuration(180).start();
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            public void run() { remove(v); }
        }, 340);
    }

    void removeNow() {
        handler.removeCallbacksAndMessages(null);
        if (shown != null) remove(shown);
        shown = null;
    }

    private void remove(View v) {
        if (v.isAttachedToWindow()) wm.removeViewImmediate(v);
    }

    /** Fills the screen, swallows touches, and treats Back as "leave". */
    private static final class Root extends FrameLayout {
        private final Actions actions;

        Root(Context c, Actions a) {
            super(c);
            actions = a;
            setClickable(true);
            setFocusableInTouchMode(true);
            setSystemUiVisibility(SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                if (e.getAction() == KeyEvent.ACTION_UP) actions.leave();
                return true;
            }
            return super.dispatchKeyEvent(e);
        }
    }

    /** Countdown ring. Runs off the clock, so it works even with animations turned off. */
    private static final class Ring extends View {
        long end;
        private final Ui ui;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF box = new RectF();

        Ring(Ui ui) {
            super(ui.c);
            this.ui = ui;
        }

        @Override
        protected void onDraw(Canvas g) {
            long left = Math.max(0, end - SystemClock.elapsedRealtime());
            float w = getWidth(), h = getHeight(), pad = ui.dp(8);
            box.set(pad, pad, w - pad, h - pad);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(ui.dp(8));
            p.setColor(0x26FFFFFF);
            g.drawOval(box, p);
            p.setColor(ui.accent);
            g.drawArc(box, -90, 360f * (1 - left / (WAIT_SECONDS * 1000f)), false, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(ui.ink);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(ui.dp(46));
            g.drawText(String.valueOf((left + 999) / 1000), w / 2,
                    h / 2 - (p.ascent() + p.descent()) / 2, p);
            if (left > 0) postInvalidateOnAnimation();
        }
    }
}
