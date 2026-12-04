package com.example.aptiai_project;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.content.Intent;
import android.net.Uri;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences("settings_prefs", MODE_PRIVATE);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        refreshSettings();

        findViewById(R.id.btnDeleteAccount).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Account")
                    .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                    .setPositiveButton("Delete", (d, w) -> {
                        Toast.makeText(this, "Account deletion request sent", Toast.LENGTH_LONG).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void refreshSettings() {
        boolean notifications = prefs.getBoolean("notifications", true);
        setupSettingOption(R.id.settingNotifications, "Notifications", R.drawable.ic_bell, 
                notifications ? "On" : "Off", v -> {
            prefs.edit().putBoolean("notifications", !notifications).apply();
            refreshSettings();
        });

        String theme = prefs.getString("theme", "System Default");
        setupSettingOption(R.id.settingTheme, "Display Theme", R.drawable.ic_menu, theme, v -> {
            String[] themes = {"Light", "Dark", "System Default"};
            new AlertDialog.Builder(this)
                    .setTitle("Select Theme")
                    .setItems(themes, (d, which) -> {
                        prefs.edit().putString("theme", themes[which]).apply();
                        applyTheme(themes[which]);
                        refreshSettings();
                    }).show();
        });

        String voice = prefs.getString("ai_voice", "Soft (Female)");
        setupSettingOption(R.id.settingVoice, "AI Voice Selection", R.drawable.ic_mic, voice, v -> {
            String[] voices = {"Soft (Female)", "Professional (Male)", "Natural (English-US)"};
            new AlertDialog.Builder(this)
                    .setTitle("Select AI Voice")
                    .setItems(voices, (d, which) -> {
                        prefs.edit().putString("ai_voice", voices[which]).apply();
                        refreshSettings();
                    }).show();
        });

        String lang = prefs.getString("language", "English (US)");
        setupSettingOption(R.id.settingLanguage, "Interview Language", R.drawable.ic_nav_interview, lang, v -> {
            String[] langs = {"English (US)", "English (UK)", "Hindi", "Spanish"};
            new AlertDialog.Builder(this)
                    .setTitle("Select Language")
                    .setItems(langs, (d, which) -> {
                        prefs.edit().putString("language", langs[which]).apply();
                        refreshSettings();
                    }).show();
        });

        setupSettingOption(R.id.settingPrivacy, "Privacy Policy", R.drawable.ic_lock, "", v -> {
            Intent intent = new Intent(this, LegalActivity.class);
            intent.putExtra("type", "privacy");
            startActivity(intent);
        });

        setupSettingOption(R.id.settingTerms, "Terms of Service", R.drawable.ic_logo, "", v -> {
            Intent intent = new Intent(this, LegalActivity.class);
            intent.putExtra("type", "terms");
            startActivity(intent);
        });
    }

    private void applyTheme(String theme) {
        switch (theme) {
            case "Light":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case "Dark":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case "System Default":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }

    private void setupSettingOption(int id, String title, int iconRes, String value, View.OnClickListener listener) {
        View view = findViewById(id);
        if (view != null) {
            ((TextView) view.findViewById(R.id.title)).setText(title);
            ((TextView) view.findViewById(R.id.value)).setText(value);
            ((android.widget.ImageView) view.findViewById(R.id.icon)).setImageResource(iconRes);
            view.setOnClickListener(listener);
        }
    }
}
