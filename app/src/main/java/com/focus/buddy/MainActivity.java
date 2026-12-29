package com.focus.buddy;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences prefs = getSharedPreferences("fb", MODE_PRIVATE);
        Set<String> chosen = new HashSet<>(prefs.getStringSet("apps", new HashSet<String>()));

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 40, 40, 40);

        button(box, "1. Turn on blocker permission", () ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        EditText minutes = new EditText(this);
        minutes.setHint("Minutes (1 to 180)");
        minutes.setInputType(InputType.TYPE_CLASS_NUMBER);
        box.addView(minutes);

        button(box, "2. Start focus", () -> {
            int m = 25;
            try { m = Integer.parseInt(minutes.getText().toString()); } catch (Exception e) { }
            m = Math.max(1, Math.min(180, m));
            prefs.edit().putLong("end", System.currentTimeMillis() + m * 60000L).apply();
            Toast.makeText(this, "Focus on for " + m + " minutes", Toast.LENGTH_LONG).show();
        });

        button(box, "Stop focus", () -> {
            prefs.edit().putLong("end", 0).apply();
            Toast.makeText(this, "Focus stopped", Toast.LENGTH_SHORT).show();
        });

        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo info : getPackageManager().queryIntentActivities(launcher, 0)) {
            String pkg = info.activityInfo.packageName;
            if (pkg.equals(getPackageName()) || pkg.equals("com.android.settings")) continue;
            CheckBox check = new CheckBox(this);
            check.setText(info.loadLabel(getPackageManager()));
            check.setChecked(chosen.contains(pkg));
            check.setOnCheckedChangeListener((view, on) -> {
                if (on) chosen.add(pkg); else chosen.remove(pkg);
                prefs.edit().putStringSet("apps", new HashSet<>(chosen)).apply();
            });
            box.addView(check);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
    }

    private void button(LinearLayout box, String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(v -> action.run());
        box.addView(b);
    }
}
