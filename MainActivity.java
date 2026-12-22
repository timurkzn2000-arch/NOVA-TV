package com.novatv.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private LinearLayout root, row;
    private final List<TextView> tiles = new ArrayList<>();
    private int selected = 0;
    private final String[] names = {"YouTube", "Happ VPN", "Приложения", "Настройки"};
    private final String[] packages = {
        "com.google.android.youtube.tv",
        "com.happproxy",
        "",
        "com.android.tv.settings"
    };
    private final String[] symbols = {"▶", "◈", "▦", "⚙"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        build();
    }

    private GradientDrawable bg(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(28);
        d.setStroke(3, stroke);
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        return t;
    }

    private void build() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(58, 34, 58, 30);
        root.setBackgroundColor(Color.rgb(8,11,20));
        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = text("NOVA", 27, Color.WHITE);
        logo.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        header.addView(logo, new LinearLayout.LayoutParams(0, 58, 1));
        TextView clock = text("SMART TV  •  HOME", 13, Color.rgb(160,170,194));
        header.addView(clock);
        root.addView(header);

        TextView hero = text("Развлечения начинаются здесь", 30, Color.WHITE);
        hero.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        hero.setPadding(28, 0, 28, 0);
        hero.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(49,58,100), Color.rgb(20,28,50), Color.rgb(13,18,31)}));
        hero.getBackground().setCornerRadius(30);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 180);
        hp.topMargin = 24; hp.bottomMargin = 28;
        root.addView(hero, hp);

        TextView section = text("МОИ ПРИЛОЖЕНИЯ", 14, Color.rgb(160,170,194));
        section.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        root.addView(section);

        row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 180);
        rp.topMargin = 14;
        root.addView(row, rp);

        for (int i=0; i<names.length; i++) {
            final int index = i;
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
            p.setMargins(5, 5, 13, 5);
            TextView tile = text(symbols[i] + "\n\n" + names[i], 18, Color.WHITE);
            tile.setFocusable(true);
            tile.setFocusableInTouchMode(true);
            tile.setBackground(bg(Color.rgb(25,31,49), Color.rgb(49,59,83)));
            tile.setOnClickListener(v -> open(index));
            tile.setOnFocusChangeListener((v, hasFocus) -> {
                v.setBackground(bg(hasFocus ? Color.rgb(58,68,105) : Color.rgb(25,31,49),
                                   hasFocus ? Color.rgb(190,170,255) : Color.rgb(49,59,83)));
                v.setScaleX(hasFocus ? 1.045f : 1f);
                v.setScaleY(hasFocus ? 1.045f : 1f);
            });
            tiles.add(tile); row.addView(tile, p);
        }
        TextView footer = text("Используйте стрелки пульта и OK", 13, Color.rgb(125,137,163));
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, 54);
        fp.topMargin = 18; root.addView(footer, fp);
        tiles.get(0).requestFocus();
    }

    private void open(int index) {
        if (index == 2) { showInstalledApps(); return; }
        String pkg = packages[index];
        if (index == 3) {
            try { startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS)); }
            catch (Exception e) { Toast.makeText(this, "Настройки недоступны", Toast.LENGTH_SHORT).show(); }
            return;
        }
        Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch != null) startActivity(launch);
        else Toast.makeText(this, names[index] + " не найдено. Установите совместимое приложение.", Toast.LENGTH_LONG).show();
    }

    private void showInstalledApps() {
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<android.content.pm.ResolveInfo> apps = pm.queryIntentActivities(query, 0);
        StringBuilder b = new StringBuilder("Приложения на телевизоре:\n\n");
        for (android.content.pm.ResolveInfo info : apps) {
            b.append(info.loadLabel(pm)).append('\n');
        }
        new android.app.AlertDialog.Builder(this)
            .setTitle("NOVA • Каталог")
            .setMessage(b.length() > 30 ? b.toString() : "Совместимые приложения не найдены.")
            .setPositiveButton("Закрыть", null).show();
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) return true;
        return super.onKeyDown(keyCode, event);
    }
}
