package io.github.gavinf97.easeoff;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.telecom.TelecomManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Lists installed apps so any of them can be added. */
public final class PickerActivity extends Activity {
    private static final class App {
        String pkg, name;
        ActivityInfo info;
    }

    private final List<App> all = new ArrayList<>();
    private final List<App> shown = new ArrayList<>();
    private Ui ui;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this, false);
        load();

        LinearLayout page = ui.box(true);
        MainActivity.fitBars(page);
        LinearLayout head = ui.box(true);
        head.setPadding(ui.dp(20), ui.dp(28), ui.dp(20), ui.dp(12));
        head.addView(ui.text("Add an app", 28, ui.ink, true));
        head.addView(ui.text("It gets the 10-second pause, then a prompt at 3 minutes. "
                + "You can change both afterwards.", 15, ui.soft, false), ui.wide(6));
        EditText find = new EditText(this);
        find.setHint("Search");
        find.setSingleLine(true);
        find.setTextSize(16);
        find.setTextColor(ui.ink);
        find.setHintTextColor(ui.soft);
        find.setBackground(ui.round(ui.card, 24));
        find.setPadding(ui.dp(20), ui.dp(12), ui.dp(20), ui.dp(12));
        head.addView(find, ui.lp(-1, ui.dp(50), 0, 16));
        page.addView(head);

        final Rows rows = new Rows();
        ListView list = new ListView(this);
        list.setDivider(null);
        list.setAdapter(rows);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> p, View v, int i, long id) {
                App a = shown.get(i);
                Store.get(PickerActivity.this).add(a.pkg, a.name);
                finish();
            }
        });
        page.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));

        find.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            public void onTextChanged(CharSequence s, int a, int c, int d) { }
            public void afterTextChanged(Editable e) {
                String q = e.toString().trim().toLowerCase(Locale.getDefault());
                shown.clear();
                for (App a : all) {
                    if (a.name.toLowerCase(Locale.getDefault()).contains(q)) shown.add(a);
                }
                rows.notifyDataSetChanged();
            }
        });
        setContentView(page);
    }

    private void load() {
        // Never put a wait in front of phone calls or settings.
        Set<String> skip = new HashSet<>();
        skip.add(getPackageName());
        skip.add(Store.KINDLE);
        skip.add(Store.HEALTH);
        skip.add("com.android.settings");
        TelecomManager t = (TelecomManager) getSystemService(Context.TELECOM_SERVICE);
        if (t != null && t.getDefaultDialerPackage() != null) skip.add(t.getDefaultDialerPackage());
        for (SessionEngine.Rule r : Store.get(this).rules) skip.add(r.pkg);

        PackageManager pm = getPackageManager();
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo ri : pm.queryIntentActivities(i, 0)) {
            if (!skip.add(ri.activityInfo.packageName)) continue;
            App a = new App();
            a.pkg = ri.activityInfo.packageName;
            a.name = ri.activityInfo.applicationInfo.loadLabel(pm).toString();
            a.info = ri.activityInfo;
            all.add(a);
        }
        Collections.sort(all, new Comparator<App>() {
            public int compare(App x, App y) {
                return x.name.compareToIgnoreCase(y.name);
            }
        });
        shown.addAll(all);
    }

    private final class Rows extends BaseAdapter {
        public int getCount() { return shown.size(); }
        public Object getItem(int i) { return shown.get(i); }
        public long getItemId(int i) { return i; }

        public View getView(int i, View old, ViewGroup parent) {
            LinearLayout row = (LinearLayout) old;
            if (row == null) {
                row = ui.box(false);
                row.setPadding(ui.dp(24), ui.dp(10), ui.dp(24), ui.dp(10));
                row.addView(new ImageView(PickerActivity.this),
                        new LinearLayout.LayoutParams(ui.dp(40), ui.dp(40)));
                TextView t = ui.text("", 16, ui.ink, false);
                t.setPadding(ui.dp(16), 0, 0, 0);
                row.addView(t);
            }
            App a = shown.get(i);
            ((ImageView) row.getChildAt(0)).setImageDrawable(
                    a.info.applicationInfo.loadIcon(getPackageManager()));
            ((TextView) row.getChildAt(1)).setText(a.name);
            return row;
        }
    }
}
