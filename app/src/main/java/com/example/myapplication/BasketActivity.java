package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class BasketActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private double basketTotal = 0.0;
    private double deliveryFee = 10.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_basket);

        dbHelper = new DatabaseHelper(this);
        deliveryFee = getSharedPreferences("LaundryApp", MODE_PRIVATE).getFloat("delivery_fee", 10.0f);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        LinearLayout itemsContainer = findViewById(R.id.basket_items_list);
        TextView tvTotal = findViewById(R.id.tv_basket_total);

        loadBasketItems(itemsContainer, tvTotal);

        findViewById(R.id.btn_pay).setOnClickListener(v -> {
            if (basketTotal > deliveryFee) {
                Intent intent = new Intent(this, PaymentActivity.class);
                intent.putExtra("TOTAL_AMOUNT", basketTotal);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Basket is empty", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadBasketItems(LinearLayout container, TextView tvTotal) {
        container.removeAllViews();
        double subtotal = 0.0;

        Cursor cursor = dbHelper.getBasketItems();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BASKET_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_PRICE));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_QUANTITY));
                double lineTotal = price * qty;
                subtotal += lineTotal;

                View itemView = LayoutInflater.from(this).inflate(R.layout.item_basket, container, false);
                TextView tvName = itemView.findViewById(R.id.tv_item_name);
                TextView tvPrice = itemView.findViewById(R.id.tv_item_price);
                View btnRemove = itemView.findViewById(R.id.btn_remove_item);

                tvName.setText(qty + "x " + name);
                tvPrice.setText(String.format(Locale.US, "GH₵ %.2f", lineTotal));

                btnRemove.setOnClickListener(v -> {
                    dbHelper.removeFromBasket(id);
                    loadBasketItems(container, tvTotal);
                    Toast.makeText(this, "Item removed from basket", Toast.LENGTH_SHORT).show();
                });

                container.addView(itemView);
            } while (cursor.moveToNext());
            cursor.close();
        }

        // Add Delivery Fee UI entry (optional visually but needed for total)
        basketTotal = subtotal + deliveryFee;
        if (subtotal == 0) basketTotal = 0; // Empty state handling
        tvTotal.setText(String.format(Locale.US, "GH₵ %.2f", basketTotal));
    }
}
