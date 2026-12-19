package com.liquidglass.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final List<AppEntry> apps = new ArrayList<>();
    private FrameLayout root;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applyWindowStyle();
        loadApps();
        buildHome();
    }

    @Override protected void onResume() {
        super.onResume();
        if (root != null) buildHome();
    }

    private void applyWindowStyle() {
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        View decor = w.getDecorView();
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (!Ui.isDark(this)) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        decor.setSystemUiVisibility(flags);
    }

    private void loadApps() {
        apps.clear();
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = getPackageManager();
        List<ResolveInfo> matches = pm.queryIntentActivities(intent, 0);
        for (ResolveInfo info : matches) {
            String pkg = info.activityInfo.packageName;
            if (getPackageName().equals(pkg)) continue;
            CharSequence label = info.loadLabel(pm);
            apps.add(new AppEntry(label == null ? pkg : label.toString(), pkg,
                    info.activityInfo.name, info.loadIcon(pm)));
        }
        Collections.sort(apps, (a, b) -> a.label.compareToIgnoreCase(b.label));
    }

    private void buildHome() {
        root = new FrameLayout(this);
        WallpaperView wallpaper = new WallpaperView(this);
        root.addView(wallpaper, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(Ui.dp(this, 20), Ui.dp(this, 42), Ui.dp(this, 20), Ui.dp(this, 22));
        page.setClipChildren(false);
        page.setClipToPadding(false);

        // iOS-like status area; the actual Android status bar remains owned by Android.
        LinearLayout status = new LinearLayout(this);
        status.setGravity(Gravity.CENTER_VERTICAL);
        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("h:mm");
        clock.setFormat24Hour("HH:mm");
        clock.setTextColor(Ui.primaryText(this));
        clock.setTextSize(14);
        clock.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        status.addView(clock, new LinearLayout.LayoutParams(0, Ui.dp(this, 24), 1));
        TextView indicators = Ui.text(this, "●  ●  ●   ▰", 11, true);
        indicators.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        status.addView(indicators);
        page.addView(status);

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(0, Ui.dp(this, 22), 0, Ui.dp(this, 14));
        LinearLayout titleStack = new LinearLayout(this);
        titleStack.setOrientation(LinearLayout.VERTICAL);
        TextView greeting = Ui.text(this, greeting(), 27, true);
        TextView dateLine = Ui.text(this, new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date()), 13, false);
        dateLine.setTextColor(Ui.secondaryText(this));
        titleStack.addView(greeting);
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(-2, -2);
        dateLp.topMargin = Ui.dp(this, 6);
        titleStack.addView(dateLine, dateLp);
        heading.addView(titleStack, new LinearLayout.LayoutParams(0, -2, 1));

        TextView settings = Ui.text(this, "⚙", 24, false);
        settings.setGravity(Gravity.CENTER);
        settings.setBackground(Ui.rounded(Ui.isDark(this) ? 0x337FFFFFFF : 0x44FFFFFF, 18, this));
        settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        Ui.touchScale(settings);
        LinearLayout.LayoutParams settingsLp = new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48));
        heading.addView(settings, settingsLp);
        page.addView(heading);

        GlassPanel dateCard = new GlassPanel(this);
        dateCard.setGlassRadiusDp(25);
        dateCard.setPadding(Ui.dp(this, 18), Ui.dp(this, 15), Ui.dp(this, 18), Ui.dp(this, 15));
        LinearLayout cardContent = new LinearLayout(this);
        cardContent.setGravity(Gravity.CENTER_VERTICAL);
        cardContent.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        TextView day = Ui.text(this, new SimpleDateFormat("EEEE", Locale.getDefault()).format(new Date()).toUpperCase(Locale.getDefault()), 11, true);
        day.setTextColor(Ui.secondaryText(this));
        TextView bigDate = Ui.text(this, new SimpleDateFormat("d", Locale.getDefault()).format(new Date()), 36, true);
        left.addView(day);
        LinearLayout.LayoutParams bigLp = new LinearLayout.LayoutParams(-2, -2);
        bigLp.topMargin = Ui.dp(this, 3);
        left.addView(bigDate, bigLp);
        cardContent.addView(left, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        TextView month = Ui.text(this, new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(new Date()), 14, true);
        TextView note = Ui.text(this, "A little moment, beautifully yours.", 11, false);
        note.setTextColor(Ui.secondaryText(this));
        right.addView(month);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(-2, -2);
        noteLp.topMargin = Ui.dp(this, 6);
        right.addView(note, noteLp);
        cardContent.addView(right);
        dateCard.addView(cardContent, new FrameLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 112));
        page.addView(dateCard, cardLp);

        LinearLayout appHeader = new LinearLayout(this);
        appHeader.setGravity(Gravity.CENTER_VERTICAL);
        appHeader.setPadding(Ui.dp(this, 2), Ui.dp(this, 22), Ui.dp(this, 2), Ui.dp(this, 13));
        TextView appTitle = Ui.text(this, "Your apps", 18, true);
        appHeader.addView(appTitle, new LinearLayout.LayoutParams(0, -2, 1));
        TextView library = Ui.text(this, "App Library  ›", 12, true);
        library.setTextColor(Ui.isDark(this) ? 0xFFE1E9FF : 0xFF315B9E);
        library.setOnClickListener(v -> startActivity(new Intent(this, AppDrawerActivity.class)));
        appHeader.addView(library);
        page.addView(appHeader);

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setClipChildren(false);
        grid.setClipToPadding(false);
        List<AppEntry> featured = featuredApps(8);
        for (int row = 0; row < 2; row++) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setGravity(Gravity.CENTER);
            for (int col = 0; col < 4; col++) {
                int index = row * 4 + col;
                View tile = index < featured.size() ? appTile(featured.get(index), false) : emptyTile();
                rowLayout.addView(tile, new LinearLayout.LayoutParams(0, Ui.dp(this, 94), 1));
            }
            grid.addView(rowLayout);
        }
        page.addView(grid);

        TextView search = Ui.text(this, "⌕    Search apps", 14, false);
        search.setTextColor(Ui.secondaryText(this));
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), 0);
        search.setBackground(Ui.rounded(Ui.isDark(this) ? 0x2EFFFFFF : 0x55FFFFFF, 22, this));
        search.setOnClickListener(v -> startActivity(new Intent(this, AppDrawerActivity.class)));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 44));
        searchLp.topMargin = Ui.dp(this, 5);
        page.addView(search, searchLp);

        View spacer = new View(this);
        page.addView(spacer, new LinearLayout.LayoutParams(1, 0, 1));

        GlassPanel dock = new GlassPanel(this);
        dock.setGlassRadiusDp(30);
        dock.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8));
        LinearLayout dockRow = new LinearLayout(this);
        dockRow.setGravity(Gravity.CENTER);
        List<AppEntry> dockApps = dockApps();
        for (int i = 0; i < 4; i++) {
            AppEntry app = i < dockApps.size() ? dockApps.get(i) : null;
            View tile = app == null ? settingsDockTile() : appTile(app, true);
            dockRow.addView(tile, new LinearLayout.LayoutParams(0, Ui.dp(this, 68), 1));
        }
        dock.addView(dockRow, new FrameLayout.LayoutParams(-1, -1));
        page.addView(dock, new LinearLayout.LayoutParams(-1, Ui.dp(this, 82)));

        TextView homeHint = Ui.text(this, "━", 18, true);
        homeHint.setGravity(Gravity.CENTER);
        homeHint.setTextColor(Ui.isDark(this) ? 0xDFFFFFFF : 0xCC20334A);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 20));
        page.addView(homeHint, hintLp);

        root.addView(page, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        GlassBackdropBinder.bind(root, wallpaper);
    }

    private String greeting() {
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }

    private List<AppEntry> featuredApps(int max) {
        List<AppEntry> out = new ArrayList<>();
        String[] preferred = {"camera", "youtube", "chrome", "whatsapp", "instagram", "photos", "play", "maps", "spotify", "gmail"};
        for (String key : preferred) {
            for (AppEntry app : apps) {
                if (!out.contains(app) && (app.label.toLowerCase(Locale.ROOT).contains(key)
                        || app.packageName.toLowerCase(Locale.ROOT).contains(key))) {
                    out.add(app);
                    break;
                }
            }
            if (out.size() >= max) break;
        }
        for (AppEntry app : apps) {
            if (!out.contains(app)) out.add(app);
            if (out.size() >= max) break;
        }
        return out;
    }

    private List<AppEntry> dockApps() {
        List<AppEntry> out = new ArrayList<>();
        String[] preferred = {"phone", "dialer", "message", "chrome", "camera", "whatsapp"};
        for (String key : preferred) {
            for (AppEntry app : apps) {
                if (!out.contains(app) && (app.label.toLowerCase(Locale.ROOT).contains(key)
                        || app.packageName.toLowerCase(Locale.ROOT).contains(key))) {
                    out.add(app);
                    break;
                }
            }
            if (out.size() >= 4) break;
        }
        for (AppEntry app : apps) {
            if (!out.contains(app)) out.add(app);
            if (out.size() >= 4) break;
        }
        return out;
    }

    private View appTile(AppEntry app, boolean dockMode) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.icon);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(Ui.dp(this, dockMode ? 43 : 53), Ui.dp(this, dockMode ? 43 : 53));
        tile.addView(icon, iconLp);
        if (!dockMode && Ui.prefs(this).getBoolean("labels", true)) {
            TextView label = Ui.text(this, app.label, 10, false);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(1);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 18));
            labelLp.topMargin = Ui.dp(this, 5);
            tile.addView(label, labelLp);
        }
        tile.setOnClickListener(v -> launch(app));
        Ui.touchScale(tile);
        return tile;
    }

    private View emptyTile() { return new View(this); }

    private View settingsDockTile() {
        TextView icon = Ui.text(this, "⚙", 29, false);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(Ui.rounded(Ui.isDark(this) ? 0x477C91B8 : 0x88FFFFFF, 16, this));
        icon.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        return icon;
    }

    private void launch(AppEntry app) {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(app.packageName);
            if (launch != null) startActivity(launch);
        } catch (Exception ignored) { }
    }

    static class AppEntry {
        final String label;
        final String packageName;
        final String activityName;
        final android.graphics.drawable.Drawable icon;
        AppEntry(String label, String packageName, String activityName, android.graphics.drawable.Drawable icon) {
            this.label = label; this.packageName = packageName; this.activityName = activityName; this.icon = icon;
        }
    }
}
