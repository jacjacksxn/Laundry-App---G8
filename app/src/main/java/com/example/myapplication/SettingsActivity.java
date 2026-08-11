package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private DatabaseHelper dbHelper;
    private SwitchMaterial switchFollowSystem, switchDarkMode;
    private View layoutDarkModeToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences("LaundryApp", MODE_PRIVATE);
        dbHelper = new DatabaseHelper(this);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.layout_change_password).setOnClickListener(v -> showChangePasswordDialog());

        switchFollowSystem = findViewById(R.id.switch_follow_system);
        switchDarkMode = findViewById(R.id.switch_dark_mode);
        layoutDarkModeToggle = findViewById(R.id.layout_dark_mode_toggle);
        
        boolean followSystem = prefs.getBoolean("follow_system", true);
        boolean isDark = prefs.getBoolean("dark_mode", false);

        switchFollowSystem.setChecked(followSystem);
        switchDarkMode.setChecked(isDark);
        
        // If following system, disable manual dark mode toggle
        layoutDarkModeToggle.setAlpha(followSystem ? 0.5f : 1.0f);
        switchDarkMode.setEnabled(!followSystem);

        switchFollowSystem.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("follow_system", isChecked).apply();
            switchDarkMode.setEnabled(!isChecked);
            layoutDarkModeToggle.setAlpha(isChecked ? 0.5f : 1.0f);
            
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            } else {
                updateTheme(switchDarkMode.isChecked());
            }
        });

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("dark_mode", isChecked).apply();
            updateTheme(isChecked);
        });

        findViewById(R.id.layout_terms).setOnClickListener(v -> 
                Toast.makeText(this, "Terms of Service", Toast.LENGTH_SHORT).show());
        
        findViewById(R.id.layout_privacy).setOnClickListener(v -> 
                Toast.makeText(this, "Privacy Policy", Toast.LENGTH_SHORT).show());
    }

    private void updateTheme(boolean isDark) {
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Update Security Pin");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 10);

        final EditText input = new EditText(this);
        input.setHint("Enter new password");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(input);

        builder.setView(layout);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newPass = input.getText().toString().trim();
            if (!newPass.isEmpty()) {
                String currentUser = prefs.getString("username", "");
                if (dbHelper.updatePassword(currentUser, newPass)) {
                    Toast.makeText(this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Password cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
