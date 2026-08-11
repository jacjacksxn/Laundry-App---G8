package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AdminLoginActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        dbHelper = new DatabaseHelper(this);

        EditText etUser = findViewById(R.id.et_admin_user);
        EditText etPass = findViewById(R.id.et_admin_pass);

        findViewById(R.id.btn_admin_login).setOnClickListener(v -> {
            try {
                String user = etUser.getText().toString().trim();
                String pass = etPass.getText().toString().trim();

                if (user.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(this, "Security credentials required", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (dbHelper.checkUser(user, pass)) {
                    String role = dbHelper.getUserRole(user);
                    if ("admin".equals(role)) {
                        // Store session
                        getSharedPreferences("LaundryApp", MODE_PRIVATE).edit().putString("username", user).apply();

                        Toast.makeText(this, "Authorized access granted", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, AdminActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Unauthorized access attempt blocked", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Invalid admin credentials", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error during authentication: " + e.getMessage(), Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
        });
    }
}
