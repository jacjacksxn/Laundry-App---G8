package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private boolean isLoginMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        TextView tvTitle = findViewById(R.id.tv_title);
        TextView tvSubtitle = findViewById(R.id.tv_subtitle);
        EditText etUsername = findViewById(R.id.et_username);
        EditText etPassword = findViewById(R.id.et_password);
        EditText etConfirmPassword = findViewById(R.id.et_confirm_password);
        EditText etEmail = findViewById(R.id.et_email);
        EditText etPhone = findViewById(R.id.et_phone);
        EditText etLocation = findViewById(R.id.et_location);
        
        View cardConfirmPassword = findViewById(R.id.card_confirm_password);
        View cardEmail = findViewById(R.id.card_email);
        View cardPhone = findViewById(R.id.card_phone);
        View cardLocation = findViewById(R.id.card_location);
        
        com.google.android.material.textfield.TextInputLayout tilUsername = findViewById(R.id.til_username);
        
        Button btnAction = findViewById(R.id.btn_action);
        TextView tvToggleMode = findViewById(R.id.tv_toggle_mode);

        tvToggleMode.setOnClickListener(v -> {
            isLoginMode = !isLoginMode;
            if (isLoginMode) {
                tvTitle.setText(R.string.welcome_back);
                tvSubtitle.setText(R.string.sign_in_continue);
                tilUsername.setHint("Username or Phone");
                cardConfirmPassword.setVisibility(View.GONE);
                cardEmail.setVisibility(View.GONE);
                cardPhone.setVisibility(View.GONE);
                cardLocation.setVisibility(View.GONE);
                btnAction.setText(R.string.login);
                tvToggleMode.setText(R.string.dont_have_account);
            } else {
                tvTitle.setText(R.string.create_account);
                tvSubtitle.setText(R.string.fill_details);
                tilUsername.setHint("Desired Username");
                cardConfirmPassword.setVisibility(View.VISIBLE);
                cardEmail.setVisibility(View.VISIBLE);
                cardPhone.setVisibility(View.VISIBLE);
                cardLocation.setVisibility(View.VISIBLE);
                btnAction.setText(R.string.register);
                tvToggleMode.setText(R.string.already_have_account);
            }
        });

        View adminPortal = findViewById(R.id.card_admin_portal);
        if (adminPortal != null) {
            adminPortal.setOnClickListener(v -> {
                Toast.makeText(LoginActivity.this, "Opening Admin Portal...", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, AdminLoginActivity.class));
            });
        }

        btnAction.setOnClickListener(v -> {
            String identifier = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (isLoginMode) {
                // Login logic
                if (identifier.isEmpty() || password.isEmpty()) {
                    Toast.makeText(this, R.string.please_enter_credentials, Toast.LENGTH_SHORT).show();
                } else if (dbHelper.checkUser(identifier, password)) {
                    // Resolve actual username (in case they logged in with phone)
                    String actualUsername = dbHelper.getActualUsername(identifier);
                    getSharedPreferences("LaundryApp", MODE_PRIVATE).edit().putString("username", actualUsername).apply();

                    Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show();
                    String role = dbHelper.getUserRole(identifier);
                    if ("admin".equals(role)) {
                        startActivity(new Intent(LoginActivity.this, AdminActivity.class));
                    } else {
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    }
                    finish();
                } else {
                    Toast.makeText(this, R.string.invalid_credentials, Toast.LENGTH_SHORT).show();
                }
            } else {
                // Register logic
                String confirmPass = etConfirmPassword.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String location = etLocation.getText().toString().trim();

                if (identifier.isEmpty() || password.isEmpty() || confirmPass.isEmpty() || email.isEmpty() || phone.isEmpty() || location.isEmpty()) {
                    Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                } else if (!password.equals(confirmPass)) {
                    Toast.makeText(this, R.string.passwords_dont_match, Toast.LENGTH_SHORT).show();
                } else {
                    if (dbHelper.addUser(identifier, password, email, phone, location)) {
                        Toast.makeText(this, R.string.reg_success, Toast.LENGTH_SHORT).show();
                        // Switch back to login mode
                        isLoginMode = true;
                        tvToggleMode.performClick();
                    } else {
                        Toast.makeText(this, R.string.reg_failed, Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}
