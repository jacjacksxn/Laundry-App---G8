package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.badge.BadgeDrawable;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private DatabaseHelper dbHelper;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        bottomNav = findViewById(R.id.bottom_nav);

        // Populate Nav Header with Real User Info
        if (navigationView != null) {
            View headerView = navigationView.getHeaderView(0);
            TextView tvHeaderName = headerView.findViewById(R.id.nav_header_name);
            TextView tvHeaderEmail = headerView.findViewById(R.id.nav_header_email);
            
            String currentUser = getSharedPreferences("LaundryApp", MODE_PRIVATE).getString("username", "Guest");
            tvHeaderName.setText(currentUser);
            
            Cursor cursor = dbHelper.getUserDetails(currentUser);
            if (cursor != null && cursor.moveToFirst()) {
                String email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL));
                tvHeaderEmail.setText(email);
                cursor.close();
            }
        }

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
                if (id == R.id.nav_orders) {
                    startActivity(new Intent(this, OrdersActivity.class));
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                } else if (id == R.id.nav_settings) {
                    startActivity(new Intent(this, SettingsActivity.class));
                } else if (id == R.id.nav_logout) {
                    getSharedPreferences("LaundryApp", MODE_PRIVATE).edit().clear().apply();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                }
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            });
        }

        // Active Order Section Navigation
        if (findViewById(R.id.btn_active_order) != null) {
            findViewById(R.id.btn_active_order).setOnClickListener(v -> 
                    startActivity(new Intent(this, OrderTrackingActivity.class)));
        }

        // Search Bar Functionality
        EditText searchServices = findViewById(R.id.search_services);
        if (searchServices != null) {
            searchServices.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                    performSearch(searchServices.getText().toString().trim());
                    return true;
                }
                return false;
            });
        }

        // Service Grid Navigation
        setupServiceClick(R.id.service_ironing, "Professional Ironing", "IRONING");
        setupServiceClick(R.id.service_wash_iron, "Wash & Iron", "WASH_IRON");
        setupServiceClick(R.id.service_dry_clean, "Dry Cleaning", "DRY_CLEAN");
        
        View btnMore = findViewById(R.id.service_more);
        if (btnMore != null) {
            btnMore.setOnClickListener(v -> startActivity(new Intent(this, MoreServicesActivity.class)));
        }

        // Bottom Navigation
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
        
        updateBadges();
        updateActiveOrderBanner();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBadges();
        updateActiveOrderBanner();
    }

    private void updateActiveOrderBanner() {
        View activeOrderCard = findViewById(R.id.btn_active_order);
        if (activeOrderCard == null) return;

        TextView tvOrderId = findViewById(R.id.tv_banner_order_id);
        TextView tvStatus = findViewById(R.id.tv_banner_status);

        String currentUser = getSharedPreferences("LaundryApp", MODE_PRIVATE).getString("username", "User");
        
        Cursor cursor = dbHelper.getAllOrders();
        Order latestOrder = null;

        if (cursor != null && cursor.moveToLast()) {
            do {
                String orderUser = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ORDER_USER));
                if (orderUser.equals(currentUser)) {
                    String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STATUS));
                    // Filter for active orders (not delivered or rejected)
                    if (!status.toLowerCase().contains("delivered") && !status.toLowerCase().contains("rejected")) {
                        latestOrder = new Order(
                            cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVICE)),
                            cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRICE)),
                            status,
                            orderUser
                        );
                        break;
                    }
                }
            } while (cursor.moveToPrevious());
            cursor.close();
        }

        if (latestOrder != null) {
            activeOrderCard.setVisibility(View.VISIBLE);
            tvOrderId.setText("Order #" + latestOrder.getId());
            tvStatus.setText("Status: " + latestOrder.getStatus());
            
            // Highlight color based on status
            String s = latestOrder.getStatus().toLowerCase();
            if (s.contains("pending")) tvStatus.setTextColor(getResources().getColor(R.color.brand_primary));
            else if (s.contains("ready") || s.contains("deliver")) tvStatus.setTextColor(getResources().getColor(R.color.brand_accent));
            else tvStatus.setTextColor(getResources().getColor(R.color.text_secondary));
        } else {
            activeOrderCard.setVisibility(View.GONE);
        }
    }

    private void updateBadges() {
        if (bottomNav == null) return;
        
        String currentUser = getSharedPreferences("LaundryApp", MODE_PRIVATE).getString("username", "User");

        // Notifications Badge
        int unreadNotifs = dbHelper.getUnreadNotificationCount();
        BadgeDrawable notifBadge = bottomNav.getOrCreateBadge(R.id.nav_notifications);
        if (unreadNotifs > 0) {
            notifBadge.setVisible(true);
            notifBadge.setNumber(unreadNotifs);
        } else {
            notifBadge.setVisible(false);
        }

        // Messages Badge
        int unreadMsgs = dbHelper.getUnreadMessageCount(currentUser);
        BadgeDrawable msgBadge = bottomNav.getOrCreateBadge(R.id.nav_messages);
        if (unreadMsgs > 0) {
            msgBadge.setVisible(true);
            msgBadge.setNumber(unreadMsgs);
        } else {
            msgBadge.setVisible(false);
        }

        // Basket Badge
        int basketCount = dbHelper.getBasketItemCount();
        BadgeDrawable basketBadge = bottomNav.getOrCreateBadge(R.id.nav_basket);
        if (basketCount > 0) {
            basketBadge.setVisible(true);
            basketBadge.setNumber(basketCount);
        } else {
            basketBadge.setVisible(false);
        }
    }

    private void setupServiceClick(int viewId, String name, String type) {
        View v = findViewById(viewId);
        if (v != null) {
            v.setOnClickListener(view -> startServiceDetail(name, type));
        }
    }

    private void startServiceDetail(String serviceName, String type) {
        Intent intent = new Intent(this, ServiceDetailActivity.class);
        intent.putExtra("SERVICE_NAME", serviceName);
        intent.putExtra("SERVICE_TYPE", type);
        startActivity(intent);
    }

    private void performSearch(String query) {
        if (query.isEmpty()) return;

        String lowerQuery = query.toLowerCase();
        
        // Search Logic for available services
        if (lowerQuery.contains("iron")) {
            startServiceDetail("Professional Ironing", "IRONING");
        } else if (lowerQuery.contains("wash") && lowerQuery.contains("iron")) {
            startServiceDetail("Wash & Iron", "WASH_IRON");
        } else if (lowerQuery.contains("dry") || lowerQuery.contains("clean")) {
            startServiceDetail("Dry Cleaning", "DRY_CLEAN");
        } else if (lowerQuery.contains("bulk") || lowerQuery.contains("family")) {
            startServiceDetail("Bulk Family Wash", "WASH_FOLD");
        } else if (lowerQuery.contains("shoe")) {
            startServiceDetail("Shoe Restoration", "DRY_CLEAN");
        } else if (lowerQuery.contains("curtain")) {
            startServiceDetail("Curtain Refresh", "DRY_CLEAN");
        } else if (lowerQuery.contains("carpet")) {
            startServiceDetail("Carpet Deep Clean", "IRONING");
        } else if (lowerQuery.contains("duvet")) {
            startServiceDetail("Duvet Cleaning", "WASH_FOLD");
        } else if (lowerQuery.contains("stain")) {
            startServiceDetail("Stain Removal", "WASH_IRON");
        } else if (lowerQuery.contains("wash")) {
            startServiceDetail("Wash & Fold", "WASH_FOLD");
        } else {
            Toast.makeText(this, "No service found for: " + query, Toast.LENGTH_SHORT).show();
        }
    }
}
