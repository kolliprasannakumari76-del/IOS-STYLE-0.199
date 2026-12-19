package com.liquidglass.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class AppDrawerActivity extends Activity {
    private final List<MainActivity.AppEntry> allApps = new ArrayList<>();
    private GridLayout grid;
    private TextView count;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (!Ui.isDark(this)) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        w.getDecorView().setSystemUiVisibility(flags);
        loadApps();
        buildUi();
    }

    private void loadApps() {
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = getPackageManager();
        for (ResolveInfo info : pm.queryIntentActivities(intent, 0)) {
            String pkg = info.activityInfo.packageName;
            if (getPackageName().equals(pkg)) continue;
            CharSequence label = info.loadLabel(pm);
            allApps.add(new MainActivity.AppEntry(label == null ? pkg : label.toString(), pkg, info.activityInfo.name, info.loadIcon(pm)));
        }
        Collections.sort(allApps, (a, b) -> a.label.compareToIgnoreCase(b.label));
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.addView(new WallpaperView(this), new FrameLayout.LayoutParams(-1, -1));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(Ui.dp(this, 20), Ui.dp(this, 46), Ui.dp(this, 20), Ui.dp(this, 12));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = Ui.text(this, "‹", 36, false);
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(v -> finish());
        top.addView(back, new LinearLayout.LayoutParams(Ui.dp(this, 42), Ui.dp(this, 42)));
        TextView title = Ui.text(this, "App Library", 24, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, -2, 1);
        titleLp.leftMargin = Ui.dp(this, 8);
        top.addView(title, titleLp);
        count = Ui.text(this, allApps.size() + " apps", 12, false);
        count.setTextColor(Ui.secondaryText(this));
        top.addView(count);
        content.addView(top);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setHint("Search your apps");
        search.setHintTextColor(Ui.secondaryText(this));
        search.setTextColor(Ui.primaryText(this));
        search.setPadding(Ui.dp(this, 17), 0, Ui.dp(this, 17), 0);
        search.setBackground(Ui.rounded(Ui.isDark(this) ? 0x3FFFFFFF : 0x66FFFFFF, 22, this));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        searchLp.topMargin = Ui.dp(this, 18);
        content.addView(search, searchLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setUseDefaultMargins(false);
        grid.setPadding(0, Ui.dp(this, 18), 0, Ui.dp(this, 24));
        scroll.addView(grid, new ScrollView.LayoutParams(-1, -2));
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollLp.topMargin = Ui.dp(this, 6);
        content.addView(scroll, scrollLp);

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(s.toString()); }
            @Override public void afterTextChanged(Editable s) { }
        });
        filter("");
        root.addView(content, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
    }

    private void filter(String query) {
        grid.removeAllViews();
        int shown = 0;
        String q = query.toLowerCase(Locale.ROOT).trim();
        for (MainActivity.AppEntry app : allApps) {
            if (!app.label.toLowerCase(Locale.ROOT).contains(q)) continue;
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            ImageView icon = new ImageView(this);
            icon.setImageDrawable(app.icon);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            tile.addView(icon, new LinearLayout.LayoutParams(Ui.dp(this, 51), Ui.dp(this, 51)));
            TextView label = Ui.text(this, app.label, 10, false);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(1);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 18));
            labelLp.topMargin = Ui.dp(this, 5);
            tile.addView(label, labelLp);
            tile.setOnClickListener(v -> {
                Intent launch = getPackageManager().getLaunchIntentForPackage(app.packageName);
                if (launch != null) startActivity(launch);
            });
            Ui.touchScale(tile);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = Ui.dp(this, 95);
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            grid.addView(tile, lp);
            shown++;
        }
        count.setText(shown + (shown == 1 ? " app" : " apps"));
    }
}
