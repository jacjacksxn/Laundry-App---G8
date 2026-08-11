package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import java.util.Locale;

public class PaymentActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RadioButton rbMomo, rbTelecel, rbCard;
    private MaterialCardView cardMomo, cardTelecel, cardCard;
    private String selectedMethod = "MTN Mobile Money";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        dbHelper = new DatabaseHelper(this);

        rbMomo = findViewById(R.id.rb_momo);
        rbTelecel = findViewById(R.id.rb_telecel);
        rbCard = findViewById(R.id.rb_card);
        
        cardMomo = findViewById(R.id.card_momo);
        cardTelecel = findViewById(R.id.card_telecel);
        cardCard = findViewById(R.id.card_card);

        TextView tvAmount = findViewById(R.id.tv_final_amount);

        // Get total from intent
        double total = getIntent().getDoubleExtra("TOTAL_AMOUNT", 0.0);
        tvAmount.setText(String.format(Locale.US, "GH₵ %.2f", total));

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Setup Selection Logic
        cardMomo.setOnClickListener(v -> selectMethod("MOMO"));
        cardTelecel.setOnClickListener(v -> selectMethod("TELECEL"));
        cardCard.setOnClickListener(v -> selectMethod("CARD"));

        findViewById(R.id.btn_pay_now).setOnClickListener(v -> {
            Toast.makeText(this, "Processing payment via " + selectedMethod + "...", Toast.LENGTH_LONG).show();

            // Simulate network delay and success
            v.postDelayed(() -> {
                finalizeOrder(total);
                
                Toast.makeText(this, String.format(Locale.US, "Payment Successful! GH₵ %.2f received.", total), Toast.LENGTH_LONG).show();
                
                // Navigate to tracking
                Intent intent = new Intent(this, OrderTrackingActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }, 2500);
        });
    }

    private void selectMethod(String type) {
        // Reset all
        rbMomo.setChecked(false);
        rbTelecel.setChecked(false);
        rbCard.setChecked(false);
        
        cardMomo.setStrokeWidth(0);
        cardTelecel.setStrokeWidth(0);
        cardCard.setStrokeWidth(0);

        // Set selected
        switch (type) {
            case "MOMO":
                rbMomo.setChecked(true);
                cardMomo.setStrokeWidth(4);
                selectedMethod = "MTN Mobile Money";
                break;
            case "TELECEL":
                rbTelecel.setChecked(true);
                cardTelecel.setStrokeWidth(4);
                selectedMethod = "Telecel Cash";
                break;
            case "CARD":
                rbCard.setChecked(true);
                cardCard.setStrokeWidth(4);
                selectedMethod = "Credit / Debit Card";
                break;
        }
    }

    private void finalizeOrder(double total) {
        String currentUser = getSharedPreferences("LaundryApp", MODE_PRIVATE).getString("username", "User");
        
        Cursor cursor = dbHelper.getBasketItems();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_PRICE));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_QUANTITY));
                
                dbHelper.insertOrder(qty + "x " + name, price * qty, "Pending", currentUser);
            } while (cursor.moveToNext());
            cursor.close();
        }

        dbHelper.clearBasket();

        dbHelper.addNotification("Payment Received", 
                String.format(Locale.US, "GH₵ %.2f paid. Your order is now being processed.", total), 
                "Just now");
    }
}
