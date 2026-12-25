package io.github.gavinf97.easeoff;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Colours and small view helpers shared by the app and the pop-ups. */
final class Ui {
    final Context c;
    final boolean dark;
    final int bg, card, ink, soft, line, accent, onAccent, tint, warn;
    private final float density;

    Ui(Context c, boolean forceDark) {
        this.c = c;
        density = c.getResources().getDisplayMetrics().density;
        dark = forceDark || (c.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        bg = dark ? 0xFF0E1512 : 0xFFF3F6F4;
        card = dark ? 0xFF19221E : 0xFFFFFFFF;
        ink = dark ? 0xFFEAF2EE : 0xFF14211C;
        soft = dark ? 0xFFA0B0A8 : 0xFF56655E;
        line = dark ? 0xFF2B3731 : 0xFFE0E7E3;
        accent = dark ? 0xFF6FD3AC : 0xFF1F7A5C;
        onAccent = dark ? 0xFF08261B : 0xFFFFFFFF;
        tint = dark ? 0xFF1F3A30 : 0xFFDDF1E8;
        warn = dark ? 0xFFFFB68A : 0xFFA8480F;
    }

    int dp(float v) {
        return Math.round(v * density);
    }

    TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setLineSpacing(0, 1.12f);
        t.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return t;
    }

    GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    Drawable press(int color, float radius) {
        return new RippleDrawable(ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x22000000),
                round(color, radius), round(0xFFFFFFFF, radius));
    }

    TextView button(String s, int fill, int color, View.OnClickListener l) {
        TextView t = text(s, 16, color, true);
        t.setGravity(Gravity.CENTER);
        t.setMinHeight(dp(54));
        t.setPadding(dp(18), dp(10), dp(18), dp(10));
        t.setBackground(press(fill, 27));
        t.setOnClickListener(l);
        return t;
    }

    LinearLayout box(boolean vertical) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        if (!vertical) l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    LinearLayout.LayoutParams lp(int w, int h, float weight, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h, weight);
        p.topMargin = dp(top);
        return p;
    }

    LinearLayout.LayoutParams wide(int top) {
        return lp(-1, -2, 0, top);
    }

    static Drawable icon(Context c, String pkg) {
        try {
            return c.getPackageManager().getApplicationIcon(pkg);
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }
}
