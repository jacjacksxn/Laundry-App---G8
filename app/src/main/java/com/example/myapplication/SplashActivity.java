package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Check for persistent session (12-hour limit)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isSessionValid()) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish();
        }, 2000);
    }

    /**
     * Checks if a user is logged in and the session hasn't expired (12 hours).
     */
    private boolean isSessionValid() {
        SharedPreferences pref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String user = pref.getString("logged_user", null);
        long loginTime = pref.getLong("login_time", 0);

        if (user == null || loginTime == 0) {
            return false;
        }

        long currentTime = System.currentTimeMillis();
        long twelveHoursInMillis = 12 * 60 * 60 * 1000;

        // Valid if current time is within 12 hours of the last login timestamp
        return (currentTime - loginTime) < twelveHoursInMillis;
    }
}
