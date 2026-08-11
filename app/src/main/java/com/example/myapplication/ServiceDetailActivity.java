package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ServiceDetailActivity extends AppCompatActivity {

    private Map<String, Integer> itemQuantities = new HashMap<>();
    private Map<String, Double> itemPrices = new HashMap<>();
    private double totalPrice = 0.0;
    private TextView tvTotalPrice;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_detail);

        dbHelper = new DatabaseHelper(this);
        // UI References
        ImageView ivImage = findViewById(R.id.iv_service_image);
        TextView tvName = findViewById(R.id.tv_service_name);
        TextView tvDesc = findViewById(R.id.tv_service_desc);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        LinearLayout itemsContainer = findViewById(R.id.items_container);

        // Get Service Data from Intent
        final String finalServiceName = getIntent().getStringExtra("SERVICE_NAME") != null 
                ? getIntent().getStringExtra("SERVICE_NAME") : "Wash & Fold";
        String serviceType = getIntent().getStringExtra("SERVICE_TYPE");
        if (serviceType == null) serviceType = "WASH_FOLD";

        tvName.setText(finalServiceName);
        setupHeader(serviceType, ivImage, tvDesc);
        populateClothingItems(serviceType, itemsContainer);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        findViewById(R.id.btn_add_to_basket).setOnClickListener(v -> {
            if (totalPrice > 0) {
                // Save selected items to database basket
                for (Map.Entry<String, Integer> entry : itemQuantities.entrySet()) {
                    if (entry.getValue() > 0) {
                        String clothName = entry.getKey();
                        int qty = entry.getValue();
                        Double priceObj = itemPrices.get(clothName);
                        double price = (priceObj != null) ? priceObj : 0.0;
                        dbHelper.addToBasket(finalServiceName + ": " + clothName, price, qty);
                    }
                }
                Toast.makeText(this, String.format(Locale.US, "Added GH₵ %.2f to basket!", totalPrice), Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Please select at least one item", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupHeader(String type, ImageView iv, TextView desc) {
        switch (type) {
            case "IRONING":
                desc.setText("Expert steam ironing for all garment types.");
                iv.setImageResource(R.drawable.iron);
                break;
            case "WASH_IRON":
                desc.setText("Deep washing and expert steam ironing.");
                iv.setImageResource(R.drawable.wash_iron);
                break;
            case "DRY_CLEAN":
                desc.setText("Premium care for your delicate fabrics.");
                iv.setImageResource(R.drawable.shoe_care); // Placeholder
                break;
            default:
                desc.setText("Professional laundry service for daily wear.");
                iv.setImageResource(R.drawable.wash_fold);
                break;
        }
    }

    private void populateClothingItems(String serviceType, LinearLayout container) {
        container.removeAllViews();
        String serviceName = getIntent().getStringExtra("SERVICE_NAME");
        if (serviceName == null) serviceName = "";
        
        String[] clothes;
        
        // Granular filtering based on Service Name and Type
        if (serviceName.contains("Ironing") || serviceType.equals("IRONING")) {
            clothes = new String[]{"T-Shirt", "Shirt", "Jeans", "Trousers", "Dress", "Skirt", "Jacket", "Suit", "Bed Sheet"};
        } else if (serviceName.contains("Curtain")) {
            clothes = new String[]{"Light Curtains", "Heavy Drapes", "Net Curtains", "Blackout Curtains"};
        } else if (serviceName.contains("Shoe")) {
            clothes = new String[]{"Sneakers", "Formal Shoes", "Leather Boots", "Sport Shoes"};
        } else if (serviceName.contains("Carpet")) {
            clothes = new String[]{"Living Room Rug", "Bedroom Carpet", "Door Mat", "Large Area Rug"};
        } else if (serviceName.contains("Leather")) {
            clothes = new String[]{"Leather Jacket", "Leather Handbag", "Leather Belt", "Leather Trousers"};
        } else if (serviceName.contains("Duvet")) {
            clothes = new String[]{"Single Duvet", "Double Duvet", "King Size Duvet", "Blanket"};
        } else if (serviceType.equals("DRY_CLEAN")) {
            clothes = new String[]{"Suit", "Blazer", "Evening Gown", "Silk Shirt", "Winter Coat"};
        } else {
            // Default WASH_FOLD / General
            clothes = new String[]{"T-Shirt", "Shirt", "Jeans", "Trousers", "Dress", "Skirt", "Shorts", "Bed Sheet"};
        }

        float savedBasePrice = getSharedPreferences("LaundryApp", MODE_PRIVATE).getFloat("base_price", 8.0f);
        double basePrice = (double) savedBasePrice;
        double multiplier = 1.0;
        
        if (serviceType.equals("DRY_CLEAN")) multiplier = 3.0;
        if (serviceType.equals("WASH_IRON")) multiplier = 1.8;
        if (serviceName.contains("Carpet")) multiplier = 10.0;
        if (serviceName.contains("Shoe")) multiplier = 4.0;

        for (final String cloth : clothes) {
            double price = basePrice * multiplier;
            if (cloth.contains("Suit") || cloth.contains("Gown")) price *= 4;
            if (cloth.contains("Jacket") || cloth.contains("Duvet")) price *= 2.5;
            if (cloth.contains("Rug") || cloth.contains("Large")) price *= 5;
            if (cloth.contains("Curtains")) price *= 3.5;

            itemPrices.put(cloth, price);
            itemQuantities.put(cloth, 0);

            View itemView = LayoutInflater.from(this).inflate(R.layout.item_clothing_selector, container, false);
            TextView tvItemName = itemView.findViewById(R.id.tv_clothing_name);
            TextView tvItemPrice = itemView.findViewById(R.id.tv_clothing_price);
            TextView tvQty = itemView.findViewById(R.id.tv_quantity);
            View btnPlus = itemView.findViewById(R.id.btn_plus);
            View btnMinus = itemView.findViewById(R.id.btn_minus);

            tvItemName.setText(cloth);
            tvItemPrice.setText(String.format(Locale.US, "GH₵ %.2f", price));

            btnPlus.setOnClickListener(v -> {
                int qty = itemQuantities.get(cloth) + 1;
                itemQuantities.put(cloth, qty);
                tvQty.setText(String.valueOf(qty));
                calculateTotal();
            });

            btnMinus.setOnClickListener(v -> {
                int qty = itemQuantities.get(cloth);
                if (qty > 0) {
                    qty--;
                    itemQuantities.put(cloth, qty);
                    tvQty.setText(String.valueOf(qty));
                    calculateTotal();
                }
            });

            container.addView(itemView);
        }
    }

    private void calculateTotal() {
        totalPrice = 0.0;
        for (String cloth : itemQuantities.keySet()) {
            totalPrice += itemQuantities.get(cloth) * itemPrices.get(cloth);
        }
        tvTotalPrice.setText(String.format(Locale.US, "GH₵ %.2f", totalPrice));
    }
}
