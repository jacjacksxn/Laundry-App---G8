package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Recommended RecyclerView
        RecyclerView rvRecommended = findViewById(R.id.rv_recommended);
        if (rvRecommended != null) {
            rvRecommended.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvRecommended.setAdapter(new RecommendedAdapter());
        }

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

        // Service Grid Navigation - All services functional with correct images
        setupServiceClick(R.id.service_ironing, getString(R.string.ironing), R.drawable.iron);
        setupServiceClick(R.id.service_wash_iron, getString(R.string.wash_iron), R.drawable.wash_iron);
        setupServiceClick(R.id.service_dry_cleaning, getString(R.string.dry_cleaning), R.drawable.washly_ui);
        setupServiceClick(R.id.service_wash_fold, getString(R.string.wash_fold), R.drawable.wash_fold);

        // More Services Popup
        View btnMore = findViewById(R.id.service_more);
        if (btnMore != null) {
            btnMore.setOnClickListener(v -> {
                PopupMenu popup = new PopupMenu(this, v);
                popup.getMenu().add(getString(R.string.bulk_wash));
                popup.getMenu().add(getString(R.string.shoe_care));
                popup.getMenu().add("Express Care");
                popup.getMenu().add("Premium Wash");
                
                popup.setOnMenuItemClickListener(item -> {
                    String title = item.getTitle().toString();
                    int img = R.drawable.washly_ui; // Default
                    
                    if (title.equals(getString(R.string.bulk_wash))) {
                        img = R.drawable.bulk_wash;
                    } else if (title.equals(getString(R.string.shoe_care))) {
                        img = R.drawable.shoe_care;
                    }
                    
                    openServiceDetail(title, img);
                    return true;
                });
                popup.show();
            });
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

    private void setupServiceClick(int viewId, String name, int imageRes) {
        View view = findViewById(viewId);
        if (view != null) {
            view.setOnClickListener(v -> openServiceDetail(name, imageRes));
        }
    }

    private void openServiceDetail(String name, int imageRes) {
        Intent intent = new Intent(this, ServiceDetailActivity.class);
        intent.putExtra("SERVICE_NAME", name);
        intent.putExtra("SERVICE_IMAGE", imageRes);
        startActivity(intent);
    }
}
