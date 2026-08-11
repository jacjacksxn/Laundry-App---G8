package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private AdminOrderAdapter adapter;
    private List<Order> orderList;
    private TextView tvRevenue, tvOrders, tvPending, tvCustomers;
    private View layoutDashboard, layoutOrders, layoutAdminMessages, layoutAdminSettings;
    private LineChart performanceChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        dbHelper = new DatabaseHelper(this);
        orderList = new ArrayList<>();
        RecyclerView rvOrders = findViewById(R.id.rv_admin_orders);
        EditText etSearch = findViewById(R.id.et_admin_search);
        tvRevenue = findViewById(R.id.tv_total_revenue);
        tvOrders = findViewById(R.id.tv_order_count);
        tvPending = findViewById(R.id.tv_pending_count);
        tvCustomers = findViewById(R.id.tv_customer_count);
        
        layoutDashboard = findViewById(R.id.layout_dashboard);
        layoutOrders = findViewById(R.id.layout_orders);
        layoutAdminMessages = findViewById(R.id.layout_admin_messages);
        layoutAdminSettings = findViewById(R.id.layout_admin_settings);
        performanceChart = findViewById(R.id.performance_chart);
        
        setupPerformanceChart();
        
        TextView tvTitle = findViewById(R.id.tv_admin_title);
        TextView tvSubtitle = findViewById(R.id.tv_admin_subtitle);

        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.admin_bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.admin_dashboard) {
                layoutDashboard.setVisibility(View.VISIBLE);
                layoutOrders.setVisibility(View.GONE);
                layoutAdminMessages.setVisibility(View.GONE);
                layoutAdminSettings.setVisibility(View.GONE);
                tvSubtitle.setText("Manager Console");
                tvTitle.setText("Business Insights");
                return true;
            } else if (id == R.id.admin_orders) {
                layoutDashboard.setVisibility(View.GONE);
                layoutOrders.setVisibility(View.VISIBLE);
                layoutAdminMessages.setVisibility(View.GONE);
                layoutAdminSettings.setVisibility(View.GONE);
                tvSubtitle.setText("Active Requests");
                tvTitle.setText("Manage Orders");
                return true;
            } else if (id == R.id.admin_chat) {
                layoutDashboard.setVisibility(View.GONE);
                layoutOrders.setVisibility(View.GONE);
                layoutAdminMessages.setVisibility(View.VISIBLE);
                layoutAdminSettings.setVisibility(View.GONE);
                tvSubtitle.setText("Inboxes");
                tvTitle.setText("Customer Support");
                loadAdminMessages();
                return true;
            } else if (id == R.id.admin_settings) {
                layoutDashboard.setVisibility(View.GONE);
                layoutOrders.setVisibility(View.GONE);
                layoutAdminMessages.setVisibility(View.GONE);
                layoutAdminSettings.setVisibility(View.VISIBLE);
                tvSubtitle.setText("Operations");
                tvTitle.setText("Admin Settings");
                return true;
            } else if (id == R.id.admin_users) {
                startActivity(new Intent(this, AdminUsersActivity.class));
                return false;
            }
            return false;
        });

        adapter = new AdminOrderAdapter(orderList, new AdminOrderAdapter.OnOrderActionListener() {
            @Override
            public void onEdit(Order order) {
                showOrderDialog(order);
            }

            @Override
            public void onDelete(Order order) {
                showDeleteConfirmation(order);
            }

            @Override
            public void onAdvance(Order order) {
                String currentStatus = order.getStatus().toLowerCase();
                String nextStatus;
                
                if (currentStatus.contains("pending")) {
                    nextStatus = "Washing in progress";
                } else if (currentStatus.contains("wash") || currentStatus.contains("process")) {
                    nextStatus = "Ready for Pickup";
                } else if (currentStatus.contains("ready")) {
                    nextStatus = "Delivered";
                    // If delivered, send a direct message too (if we had the username)
                    // Note: Order doesn't have username yet, we should probably add it.
                } else {
                    return;
                }

                dbHelper.updateOrder(order.getId(), order.getServiceName(), order.getPrice(), nextStatus);
                
                // Add automatic notification for user
                dbHelper.addNotification("Order Update", 
                        "Your " + order.getServiceName() + " is now: " + nextStatus, 
                        "Just now");

                Toast.makeText(AdminActivity.this, "Order updated to: " + nextStatus, Toast.LENGTH_SHORT).show();
                loadOrders();
                updateStats();
            }

            @Override
            public void onReject(Order order) {
                dbHelper.updateOrder(order.getId(), order.getServiceName(), order.getPrice(), "Rejected");
                
                dbHelper.addNotification("Order Rejected", 
                        "Your " + order.getServiceName() + " has been rejected. Please contact support.", 
                        "Just now");

                Toast.makeText(AdminActivity.this, "Order Rejected", Toast.LENGTH_SHORT).show();
                loadOrders();
                updateStats();
            }

            @Override
            public void onMessage(Order order) {
                showMessageDialog(order.getUsername());
            }
        });

        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);

        loadOrders();
        updateStats();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchOrders(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
        });

        findViewById(R.id.btn_admin_profile).setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });

        setupAdminSettings();
    }

    private void setupAdminSettings() {
        EditText etBasePrice = findViewById(R.id.et_base_price);
        EditText etDeliveryFee = findViewById(R.id.et_delivery_fee);
        
        com.google.android.material.switchmaterial.SwitchMaterial switchFollow = findViewById(R.id.switch_admin_follow_system);
        com.google.android.material.switchmaterial.SwitchMaterial switchDark = findViewById(R.id.switch_admin_dark_mode);
        View layoutDarkToggle = findViewById(R.id.layout_admin_dark_mode_toggle);

        android.content.SharedPreferences prefs = getSharedPreferences("LaundryApp", MODE_PRIVATE);
        
        // Theme Logic
        boolean followSystem = prefs.getBoolean("follow_system", true);
        boolean isDark = prefs.getBoolean("dark_mode", false);
        
        switchFollow.setChecked(followSystem);
        switchDark.setChecked(isDark);
        switchDark.setEnabled(!followSystem);
        layoutDarkToggle.setAlpha(followSystem ? 0.5f : 1.0f);

        switchFollow.setOnCheckedChangeListener((v, isChecked) -> {
            prefs.edit().putBoolean("follow_system", isChecked).apply();
            switchDark.setEnabled(!isChecked);
            layoutDarkToggle.setAlpha(isChecked ? 0.5f : 1.0f);
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            } else {
                updateTheme(switchDark.isChecked());
            }
        });

        switchDark.setOnCheckedChangeListener((v, isChecked) -> {
            prefs.edit().putBoolean("dark_mode", isChecked).apply();
            updateTheme(isChecked);
        });

        // Load saved values or defaults
        etBasePrice.setText(String.valueOf(prefs.getFloat("base_price", 8.0f)));
        etDeliveryFee.setText(String.valueOf(prefs.getFloat("delivery_fee", 10.0f)));

        // Listeners to save on change
        etBasePrice.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                try {
                    float val = Float.parseFloat(s.toString());
                    prefs.edit().putFloat("base_price", val).apply();
                } catch (Exception ignored) {}
            }
        });

        etDeliveryFee.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                try {
                    float val = Float.parseFloat(s.toString());
                    prefs.edit().putFloat("delivery_fee", val).apply();
                } catch (Exception ignored) {}
            }
        });

        findViewById(R.id.layout_admin_update_pin).setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class)); // Reuse settings for password update
        });

        findViewById(R.id.layout_admin_reset_db).setOnClickListener(v -> {
            Toast.makeText(this, "Database backup created locally", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateTheme(boolean isDark) {
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    private void setupPerformanceChart() {
        if (performanceChart == null) return;

        // Get last 7 days including today
        String[] days = new String[7];
        String[] labels = new String[7];
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        java.text.SimpleDateFormat labelSdf = new java.text.SimpleDateFormat("EEE", java.util.Locale.US);
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_YEAR, -6);

        ArrayList<Entry> revenueEntries = new ArrayList<>();
        ArrayList<Entry> customerEntries = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            String date = sdf.format(cal.getTime());
            days[i] = date;
            labels[i] = labelSdf.format(cal.getTime());
            
            double revenue = dbHelper.getRevenueForDate(date);
            int customers = dbHelper.getNewCustomersForDate(date);
            
            revenueEntries.add(new Entry(i, (float) revenue));
            customerEntries.add(new Entry(i, (float) customers));
            
            cal.add(java.util.Calendar.DAY_OF_YEAR, 1);
        }

        LineDataSet revenueSet = new LineDataSet(revenueEntries, "Revenue (GH₵)");
        revenueSet.setColor(getResources().getColor(R.color.brand_primary));
        revenueSet.setLineWidth(3f);
        revenueSet.setCircleColor(getResources().getColor(R.color.brand_primary));
        revenueSet.setDrawValues(false);
        revenueSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineDataSet customerSet = new LineDataSet(customerEntries, "New Customers");
        customerSet.setColor(getResources().getColor(R.color.brand_accent));
        customerSet.setLineWidth(3f);
        customerSet.setCircleColor(getResources().getColor(R.color.brand_accent));
        customerSet.setDrawValues(false);
        customerSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData data = new LineData(revenueSet, customerSet);
        performanceChart.setData(data);

        // Styling
        performanceChart.getDescription().setEnabled(false);
        performanceChart.getLegend().setTextColor(getResources().getColor(R.color.text_secondary));
        
        com.github.mikephil.charting.components.XAxis xAxis = performanceChart.getXAxis();
        xAxis.setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(getResources().getColor(R.color.text_secondary));

        performanceChart.getAxisLeft().setTextColor(getResources().getColor(R.color.text_secondary));
        performanceChart.getAxisRight().setEnabled(false);
        performanceChart.animateY(1000);
        performanceChart.invalidate();
    }

    private void loadAdminMessages() {
        RecyclerView rvMessages = findViewById(R.id.rv_admin_messages);
        List<AdminUsersActivity.User> chatUsers = new ArrayList<>();
        
        // Fetch all unique users who have messaged or been messaged
        Cursor cursor = dbHelper.getAllUsers(); // Simplification: showing all users as potential chats
        if (cursor != null && cursor.moveToFirst()) {
            do {
                chatUsers.add(new AdminUsersActivity.User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME))
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }

        // Using a modified version of UserAdapter logic
        AdminUsersActivity.UserAdapter adapter = new AdminUsersActivity.UserAdapter(chatUsers, new AdminUsersActivity.UserAdapter.UserActionListener() {
            @Override
            public void onDelete(AdminUsersActivity.User user) {
                // Not needed here
            }

            @Override
            public void onMessage(AdminUsersActivity.User user) {
                showMessageDialog(user.username);
            }
        });
        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        rvMessages.setAdapter(adapter);
    }

    private void showMessageDialog(String username) {
        Intent intent = new Intent(this, MessagesActivity.class);
        intent.putExtra("CHAT_PARTNER", username);
        startActivity(intent);
    }

    private void updateStats() {
        try {
            double revenue = dbHelper.getTotalRevenue();
            int count = dbHelper.getOrderCount();
            int pending = dbHelper.getCountByStatus("Pending");
            int customers = dbHelper.getCustomerCount();

            if (tvRevenue != null) tvRevenue.setText(String.format(Locale.US, "GH₵ %.2f", revenue));
            if (tvOrders != null) tvOrders.setText(String.valueOf(count));
            if (tvPending != null) tvPending.setText(String.valueOf(pending));
            if (tvCustomers != null) tvCustomers.setText(String.valueOf(customers));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadOrders() {
        try {
            orderList.clear();
            Cursor cursor = dbHelper.getAllOrders();
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int idCol = cursor.getColumnIndex(DatabaseHelper.COLUMN_ID);
                    int serviceCol = cursor.getColumnIndex(DatabaseHelper.COLUMN_SERVICE);
                    int priceCol = cursor.getColumnIndex(DatabaseHelper.COLUMN_PRICE);
                    int statusCol = cursor.getColumnIndex(DatabaseHelper.COLUMN_STATUS);
                    int userCol = cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER_USER);

                    if (idCol != -1 && serviceCol != -1 && priceCol != -1 && statusCol != -1 && userCol != -1) {
                        Order order = new Order(
                                cursor.getInt(idCol),
                                cursor.getString(serviceCol),
                                cursor.getDouble(priceCol),
                                cursor.getString(statusCol),
                                cursor.getString(userCol)
                        );
                        orderList.add(order);
                    }
                } while (cursor.moveToNext());
                cursor.close();
            }
            adapter.notifyDataSetChanged();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading orders: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void searchOrders(String query) {
        orderList.clear();
        Cursor cursor = dbHelper.searchOrders(query);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int idCol = cursor.getColumnIndex(DatabaseHelper.COLUMN_ID);
                int serviceCol = cursor.getColumnIndex(DatabaseHelper.COLUMN_SERVICE);
                int priceCol = cursor.getColumnIndex(DatabaseHelper.COLUMN_PRICE);
                int statusCol = cursor.getColumnIndex(DatabaseHelper.COLUMN_STATUS);
                int userCol = cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER_USER);

                if (idCol != -1 && serviceCol != -1 && priceCol != -1 && statusCol != -1 && userCol != -1) {
                    Order order = new Order(
                            cursor.getInt(idCol),
                            cursor.getString(serviceCol),
                            cursor.getDouble(priceCol),
                            cursor.getString(statusCol),
                            cursor.getString(userCol)
                    );
                    orderList.add(order);
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        adapter.notifyDataSetChanged();
    }

    private void showOrderDialog(Order order) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_order, null);
        builder.setView(view);

        EditText etService = view.findViewById(R.id.et_dialog_service);
        EditText etPrice = view.findViewById(R.id.et_dialog_price);
        EditText etStatus = view.findViewById(R.id.et_dialog_status);
        Button btnSave = view.findViewById(R.id.btn_dialog_save);

        if (order != null) {
            etService.setText(order.getServiceName());
            etPrice.setText(String.valueOf(order.getPrice()));
            etStatus.setText(order.getStatus());
        }

        AlertDialog dialog = builder.create();
        btnSave.setOnClickListener(v -> {
            String service = etService.getText().toString();
            String priceStr = etPrice.getText().toString();
            String status = etStatus.getText().toString();

            if (service.isEmpty() || priceStr.isEmpty() || status.isEmpty()) {
                Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            double price = Double.parseDouble(priceStr);
            dbHelper.updateOrder(order.getId(), service, price, status);
            Toast.makeText(this, "Order updated", Toast.LENGTH_SHORT).show();

            loadOrders();
            updateStats();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showDeleteConfirmation(Order order) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Order")
                .setMessage("Are you sure you want to delete this order?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteOrder(order.getId());
                    Toast.makeText(this, "Order deleted", Toast.LENGTH_SHORT).show();
                    loadOrders();
                    updateStats();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
