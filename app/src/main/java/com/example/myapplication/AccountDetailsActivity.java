package com.example.myapplication;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AccountDetailsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etUser, etEmail, etPhone, etLocation;
    private View btnSave, btnEditToggle;
    private String currentUsername;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_details);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("LaundryApp", MODE_PRIVATE);
        currentUsername = prefs.getString("username", "");

        etUser = findViewById(R.id.et_detail_username);
        etEmail = findViewById(R.id.et_detail_email);
        etPhone = findViewById(R.id.et_detail_phone);
        etLocation = findViewById(R.id.et_detail_location);
        btnSave = findViewById(R.id.btn_save);
        btnEditToggle = findViewById(R.id.btn_edit_toggle);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        loadUserData();

        btnEditToggle.setOnClickListener(v -> toggleEditMode());

        btnSave.setOnClickListener(v -> saveChanges());
    }

    private void loadUserData() {
        Cursor cursor = dbHelper.getUserDetails(currentUsername);
        if (cursor != null && cursor.moveToFirst()) {
            etUser.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME)));
            etEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL)));
            etPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE)));
            etLocation.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOCATION)));
            cursor.close();
        }
    }

    private void toggleEditMode() {
        isEditMode = !isEditMode;
        etUser.setEnabled(isEditMode);
        etEmail.setEnabled(isEditMode);
        etPhone.setEnabled(isEditMode);
        etLocation.setEnabled(isEditMode);
        
        btnSave.setVisibility(isEditMode ? View.VISIBLE : View.GONE);
        ((android.widget.Button)btnEditToggle).setText(isEditMode ? "Cancel" : "Edit Profile");
    }

    private void saveChanges() {
        String newUser = etUser.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (newUser.isEmpty() || email.isEmpty() || phone.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.updateUserDetails(currentUsername, newUser, email, phone, location)) {
            // Update session if username changed
            if (!currentUsername.equals(newUser)) {
                getSharedPreferences("LaundryApp", MODE_PRIVATE).edit().putString("username", newUser).apply();
                currentUsername = newUser;
            }
            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
            toggleEditMode();
        } else {
            Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
        }
    }
}
