package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);

        // Header Navigation & Drawer Toggle
        View btnMenu = findViewById(R.id.btn_menu);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        }

        View btnProfile = findViewById(R.id.btn_profile);
        if (btnProfile != null) {
            btnProfile.setOnClickListener(v -> 
                    startActivity(new Intent(this, ProfileActivity.class)));
        }

        // Side Menu Clicks
        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_history) {
                    // Start Transaction History Activity (if exists)
                    startActivity(new Intent(this, OrdersActivity.class));
                } else if (id == R.id.nav_orders) {
                    startActivity(new Intent(this, OrdersActivity.class));
                } else if (id == R.id.nav_settings) {
                    startActivity(new Intent(this, ProfileActivity.class));
                }
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            });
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

        // Service Grid Navigation
        setupServiceClick(R.id.service_ironing, "IRONING");
        setupServiceClick(R.id.service_wash_iron, "WASH_IRON");
        setupServiceClick(R.id.service_dry_clean, "DRY_CLEAN");

        // More Services
        View btnMore = findViewById(R.id.service_more);
        if (btnMore != null) {
            btnMore.setOnClickListener(v -> startActivity(new Intent(this, MoreServicesActivity.class)));
        }

        // Search Bar Navigation
        EditText searchServices = findViewById(R.id.search_services);
        if (searchServices != null) {
            searchServices.setOnClickListener(v -> openServiceDetail("WASH_FOLD"));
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

    private void setupServiceClick(int viewId, String type) {
        View v = findViewById(viewId);
        if (v != null) {
            v.setOnClickListener(view -> openServiceDetail(type));
        }
    }

    private void openServiceDetail(String type) {
        Intent intent = new Intent(this, ServiceDetailActivity.class);
        intent.putExtra("SERVICE_TYPE", type);
        startActivity(intent);
    }
}
