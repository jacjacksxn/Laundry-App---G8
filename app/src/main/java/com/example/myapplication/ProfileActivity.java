package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);

        String currentUser = getSharedPreferences("LaundryApp", MODE_PRIVATE).getString("username", "User");
        TextView tvUserName = findViewById(R.id.tvUserName);
        TextView tvActiveCount = findViewById(R.id.tv_active_orders_count);
        
        if (tvUserName != null) {
            tvUserName.setText(currentUser);
        }

        if (tvActiveCount != null) {
            int count = dbHelper.getActiveOrderCountForUser(currentUser);
            tvActiveCount.setText(String.valueOf(count));
        }

        View btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        View menuAccountDetails = findViewById(R.id.menuAccountDetails);
        if (menuAccountDetails != null) {
            menuAccountDetails.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, AccountDetailsActivity.class));
            });
        }

        View menuPastOrders = findViewById(R.id.menuPastOrders);
        if (menuPastOrders != null) {
            menuPastOrders.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, OrdersActivity.class));
            });
        }

        View btnLogout = findViewById(R.id.btn_logout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                getSharedPreferences("LaundryApp", MODE_PRIVATE).edit().clear().apply();
                Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        }
    }
}
