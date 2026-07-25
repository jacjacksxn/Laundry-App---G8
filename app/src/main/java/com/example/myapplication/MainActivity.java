package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Header Navigation
        if (findViewById(R.id.btn_profile) != null) {
            findViewById(R.id.btn_profile).setOnClickListener(v -> 
                    startActivity(new Intent(this, ProfileActivity.class)));
        }

        // Active Order Section Navigation
        if (findViewById(R.id.btn_order_history) != null) {
            findViewById(R.id.btn_order_history).setOnClickListener(v -> 
                    startActivity(new Intent(this,OrdersActivity.class)));
        }

        if (findViewById(R.id.btn_active_order) != null) {
            findViewById(R.id.btn_active_order).setOnClickListener(v -> 
                    startActivity(new Intent(this, OrderTrackingActivity.class)));
        }

        // Search Bar Navigation
        EditText searchServices = findViewById(R.id.search_services);
        if (searchServices != null) {
            searchServices.setOnClickListener(v -> 
                    startActivity(new Intent(this, ServiceDetailActivity.class)));
        }

        // Service Grid Navigation
        if (findViewById(R.id.service_ironing) != null) {
            findViewById(R.id.service_ironing).setOnClickListener(v -> 
                    startServiceDetail("Ironing"));
        }

        if (findViewById(R.id.service_wash_iron) != null) {
            findViewById(R.id.service_wash_iron).setOnClickListener(v -> 
                    startServiceDetail("Wash & Iron"));
        }

        if (findViewById(R.id.service_dry_cleaning) != null) {
            findViewById(R.id.service_dry_cleaning).setOnClickListener(v -> 
                    startServiceDetail("Dry Cleaning"));
        }

        if (findViewById(R.id.service_wash_fold) != null) {
            findViewById(R.id.service_wash_fold).setOnClickListener(v -> 
                    startServiceDetail("Wash & Fold"));
        }

        if (findViewById(R.id.service_more) != null) {
            findViewById(R.id.service_more).setOnClickListener(v -> 
                    startActivity(new Intent(this, MoreServicesActivity.class)));
        }

        // Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    return true;
                } else if (id == R.id.nav_basket) {
                    startActivity(new Intent(this, BasketActivity.class));
                    return true;
                } else if (id == R.id.nav_notifications) {
                    startActivity(new Intent(this, NotificationsActivity.class));
                    return true;
                } else if (id == R.id.nav_messages) {
                    startActivity(new Intent(this, MessagesActivity.class));
                    return true;
                }
                return true;
            });
        }
    }

    private void startServiceDetail(String serviceName) {
        Intent intent = new Intent(this, ServiceDetailActivity.class);
        intent.putExtra("SERVICE_NAME", serviceName);
        startActivity(intent);
    }
}
