package com.liquidglass.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

public class SettingsActivity extends Activity {
    private LinearLayout content;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (!Ui.isDark(this)) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        w.getDecorView().setSystemUiVisibility(flags);
        buildUi();
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        WallpaperView wallpaper = new WallpaperView(this);
        root.addView(wallpaper, new FrameLayout.LayoutParams(-1, -1));
        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(Ui.dp(this, 20), Ui.dp(this, 46), Ui.dp(this, 20), Ui.dp(this, 28));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = Ui.text(this, "‹", 36, false);
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(v -> finish());
        top.addView(back, new LinearLayout.LayoutParams(Ui.dp(this, 42), Ui.dp(this, 44)));
        TextView title = Ui.text(this, "Settings", 28, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, -2, 1);
        titleLp.leftMargin = Ui.dp(this, 7);
        top.addView(title, titleLp);
        content.addView(top);

        TextView subtitle = Ui.text(this, "Make your experience yours.", 13, false);
        subtitle.setTextColor(Ui.secondaryText(this));
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.leftMargin = Ui.dp(this, 49);
        subLp.bottomMargin = Ui.dp(this, 20);
        content.addView(subtitle, subLp);

        addSection("CONNECTIVITY");
        GlassPanel connectivity = panel();
        LinearLayout connectionRows = rowsIn(connectivity);
        addRow(connectionRows, "◉", "Wi-Fi", "Manage wireless networks", null, () -> openSystem(Settings.Panel.ACTION_INTERNET_CONNECTIVITY, Settings.ACTION_WIFI_SETTINGS));
        addDivider(connectionRows);
        addRow(connectionRows, "ᛒ", "Bluetooth", "Connect accessories and devices", null, () -> openSystem(Settings.Panel.ACTION_BLUETOOTH, Settings.ACTION_BLUETOOTH_SETTINGS));
        addPanel(connectivity);

        addSection("PERSONALISATION");
        GlassPanel personal = panel();
        LinearLayout personalRows = rowsIn(personal);
        addToggleRow(personalRows, "◐", "Dark appearance", "Use a deeper glass palette", "dark", true);
        addDivider(personalRows);
        addToggleRow(personalRows, "▦", "Icon labels", "Show app names on the Home Screen", "labels", true);
        addDivider(personalRows);
        addToggleRow(personalRows, "⌁", "Haptic feedback", "Subtle touch response inside the launcher", "haptics", false);
        addPanel(personal);

        addSection("SYSTEM");
        GlassPanel system = panel();
        LinearLayout systemRows = rowsIn(system);
        addRow(systemRows, "☼", "Display & brightness", "Brightness, screen timeout and text size", "›", () -> openSystem(Settings.ACTION_DISPLAY_SETTINGS, Settings.ACTION_SETTINGS));
        addDivider(systemRows);
        addRow(systemRows, "♫", "Sounds & vibration", "Ringtone, volume and vibration", "›", () -> openSystem(Settings.ACTION_SOUND_SETTINGS, Settings.ACTION_SETTINGS));
        addDivider(systemRows);
        addRow(systemRows, "◌", "Notifications", "App alerts and notification access", "›", () -> openSystem(Settings.ACTION_NOTIFICATION_SETTINGS, Settings.ACTION_SETTINGS));
        addDivider(systemRows);
        addRow(systemRows, "◇", "Privacy & security", "Permissions and device security", "›", () -> openSystem(Settings.ACTION_SECURITY_SETTINGS, Settings.ACTION_SETTINGS));
        addDivider(systemRows);
        addRow(systemRows, "ⓘ", "About this launcher", "Version 1.0 · Native glass interface", "›", this::showAbout);
        addPanel(system);

        TextView footer = Ui.text(this, "LIQUID GLASS  •  MADE FOR ANDROID", 10, true);
        footer.setTextColor(Ui.secondaryText(this));
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 45));
        footerLp.topMargin = Ui.dp(this, 10);
        content.addView(footer, footerLp);
        setContentView(root);
        GlassBackdropBinder.bind(root, wallpaper);
    }

    private void addSection(String label) {
        TextView heading = Ui.text(this, label, 10, true);
        heading.setTextColor(Ui.secondaryText(this));
        heading.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 29));
        lp.leftMargin = Ui.dp(this, 12);
        lp.topMargin = Ui.dp(this, 7);
        content.addView(heading, lp);
    }

    private GlassPanel panel() {
        GlassPanel p = new GlassPanel(this);
        p.setGlassRadiusDp(22);
        p.setPadding(Ui.dp(this, 14), Ui.dp(this, 3), Ui.dp(this, 14), Ui.dp(this, 3));
        return p;
    }

    private void addPanel(GlassPanel panel) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = Ui.dp(this, 14);
        content.addView(panel, lp);
    }

    private LinearLayout rowsIn(GlassPanel panel) {
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        panel.addView(rows, new FrameLayout.LayoutParams(-1, -2));
        return rows;
    }

    private void addDivider(LinearLayout panel) {
        View divider = new View(this);
        divider.setBackgroundColor(Ui.isDark(this) ? 0x25FFFFFF : 0x287284A0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 0.7f));
        lp.leftMargin = Ui.dp(this, 45);
        lp.rightMargin = Ui.dp(this, 4);
        panel.addView(divider, lp);
    }

    private void addRow(LinearLayout panel, String icon, String title, String detail, String trailing, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.dp(this, 2), Ui.dp(this, 9), Ui.dp(this, 2), Ui.dp(this, 9));
        TextView symbol = Ui.text(this, icon, 20, false);
        symbol.setGravity(Gravity.CENTER);
        symbol.setTextColor(Ui.isDark(this) ? 0xFFE6EEFF : 0xFF395C8E);
        row.addView(symbol, new LinearLayout.LayoutParams(Ui.dp(this, 37), Ui.dp(this, 42)));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView name = Ui.text(this, title, 14, false);
        TextView description = Ui.text(this, detail, 10, false);
        description.setTextColor(Ui.secondaryText(this));
        labels.addView(name);
        LinearLayout.LayoutParams detailLp = new LinearLayout.LayoutParams(-1, -2);
        detailLp.topMargin = Ui.dp(this, 4);
        labels.addView(description, detailLp);
        LinearLayout.LayoutParams labelsLp = new LinearLayout.LayoutParams(0, -2, 1);
        labelsLp.leftMargin = Ui.dp(this, 8);
        row.addView(labels, labelsLp);
        TextView end = Ui.text(this, trailing == null ? "" : trailing, 23, false);
        end.setTextColor(Ui.secondaryText(this));
        end.setGravity(Gravity.CENTER);
        row.addView(end, new LinearLayout.LayoutParams(Ui.dp(this, 28), Ui.dp(this, 42)));
        row.setOnClickListener(v -> action.run());
        Ui.touchScale(row);
        panel.addView(row, new LinearLayout.LayoutParams(-1, Ui.dp(this, 61)));
    }

    private void addToggleRow(LinearLayout panel, String icon, String title, String detail, String key, boolean defaultValue) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.dp(this, 2), Ui.dp(this, 8), Ui.dp(this, 2), Ui.dp(this, 8));
        TextView symbol = Ui.text(this, icon, 20, false);
        symbol.setGravity(Gravity.CENTER);
        symbol.setTextColor(Ui.isDark(this) ? 0xFFE6EEFF : 0xFF395C8E);
        row.addView(symbol, new LinearLayout.LayoutParams(Ui.dp(this, 37), Ui.dp(this, 42)));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(Ui.text(this, title, 14, false));
        TextView description = Ui.text(this, detail, 10, false);
        description.setTextColor(Ui.secondaryText(this));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, -2);
        dlp.topMargin = Ui.dp(this, 4);
        labels.addView(description, dlp);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, -2, 1);
        llp.leftMargin = Ui.dp(this, 8);
        row.addView(labels, llp);
        Switch toggle = new Switch(this);
        toggle.setChecked(Ui.prefs(this).getBoolean(key, defaultValue));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            Ui.prefs(this).edit().putBoolean(key, checked).apply();
            if ("dark".equals(key)) recreate();
        });
        row.addView(toggle);
        panel.addView(row, new LinearLayout.LayoutParams(-1, Ui.dp(this, 61)));
    }

    private void openSystem(String preferredAction, String fallbackAction) {
        try {
            startActivity(new Intent(preferredAction));
        } catch (Exception first) {
            try { startActivity(new Intent(fallbackAction)); }
            catch (Exception ignored) { }
        }
    }

    private void showAbout() {
        new AlertDialog.Builder(this)
                .setTitle("Liquid Glass Launcher")
                .setMessage("Version 1.0\n\nA native Android home-screen experience with translucent glass, edge reflections and a custom Settings interface. This launcher does not replace Vivo firmware or Android system controls.")
                .setPositiveButton("Done", null)
                .show();
    }
}
