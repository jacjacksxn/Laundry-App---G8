package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class OrderTrackingActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tracking);

        dbHelper = new DatabaseHelper(this);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        View btnContact = findViewById(R.id.btn_contact_support); // I should add this ID
        if (btnContact != null) {
            btnContact.setOnClickListener(v -> startActivity(new Intent(this, MessagesActivity.class)));
        }

        loadLatestOrder();
    }

    private void loadLatestOrder() {
        String currentUser = getSharedPreferences("LaundryApp", MODE_PRIVATE).getString("username", "User");
        
        // Find the most recent order for this user
        // We'll query all orders and find the last one belonging to the user
        Cursor cursor = dbHelper.getAllOrders();
        Order latestOrder = null;

        if (cursor != null && cursor.moveToLast()) {
            do {
                String orderUser = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ORDER_USER));
                if (orderUser.equals(currentUser)) {
                    latestOrder = new Order(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVICE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRICE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STATUS)),
                        orderUser
                    );
                    break;
                }
            } while (cursor.moveToPrevious());
            cursor.close();
        }

        if (latestOrder != null) {
            updateUI(latestOrder);
        } else {
            // Empty state handling
            ((TextView)findViewById(R.id.tvTitle)).setText("No Active Orders");
        }
    }

    private void updateUI(Order order) {
        TextView tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText("Track Order #" + order.getId());

        TextView tvAmount = findViewById(R.id.tv_tracking_amount);
        if (tvAmount != null) tvAmount.setText(String.format(Locale.US, "GH₵ %.2f", order.getPrice()));

        TextView tvStatusBadge = findViewById(R.id.tv_tracking_status_badge);
        if (tvStatusBadge != null) tvStatusBadge.setText(order.getStatus());

        // Update Timeline
        ImageView step1 = findViewById(R.id.step1_indicator);
        ImageView step2 = findViewById(R.id.step2_indicator);
        ImageView step3 = findViewById(R.id.step3_indicator);
        View line1 = findViewById(R.id.line1);
        View line2 = findViewById(R.id.line2);

        if (step1 == null || step2 == null || step3 == null) return;

        String status = order.getStatus().toLowerCase();

        // Step 1: Order Received (Always active)
        step1.setBackgroundResource(R.drawable.shape_circle_active);
        
        // Step 2: In Process (Washing/Processing)
        if (status.contains("wash") || status.contains("process") || status.contains("ready") || status.contains("deliver")) {
            step2.setBackgroundResource(R.drawable.shape_circle_active);
            if (line1 != null) line1.setBackgroundColor(getResources().getColor(R.color.brand_accent));
        } else {
            step2.setBackgroundResource(R.drawable.shape_circle_inactive);
            if (line1 != null) line1.setBackgroundColor(getResources().getColor(R.color.divider));
        }

        // Step 3: Delivering/Delivered
        if (status.contains("deliver") || status.contains("complete") || status.contains("ready")) {
            // Note: "Ready for pickup" is often grouped with step 3 or a separate one, 
            // but here we have step 3 as "Delivering"
            if (status.contains("deliver") || status.contains("complete")) {
                step3.setBackgroundResource(R.drawable.shape_circle_active);
                if (line2 != null) line2.setBackgroundColor(getResources().getColor(R.color.brand_accent));
            } else {
                step3.setBackgroundResource(R.drawable.shape_circle_inactive);
                if (line2 != null) line2.setBackgroundColor(getResources().getColor(R.color.divider));
            }
        }
    }
}
