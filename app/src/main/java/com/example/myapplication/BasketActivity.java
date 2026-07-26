package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BasketActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_basket);

        // Get data from intent
        String serviceName = getIntent().getStringExtra("SERVICE_NAME");
        String servicePrice = getIntent().getStringExtra("SERVICE_PRICE");
        String totalPrice = getIntent().getStringExtra("TOTAL_PRICE");

        // Update UI with dynamic data
        TextView tvServiceName = findViewById(R.id.tv_basket_service_name);
        TextView tvServicePrice = findViewById(R.id.tv_basket_service_price);
        TextView tvTotalAmount = findViewById(R.id.tv_total_price);

        if (serviceName != null && tvServiceName != null) tvServiceName.setText(serviceName);
        if (servicePrice != null && tvServicePrice != null) tvServicePrice.setText(servicePrice);
        if (totalPrice != null && tvTotalAmount != null) tvTotalAmount.setText(totalPrice);

        ImageButton btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        RadioGroup rgPayment = findViewById(R.id.rg_payment_methods);

        Button btnPay = findViewById(R.id.btn_pay);
        if (btnPay != null) {
            btnPay.setOnClickListener(v -> {
                String paymentMethod = "Payment Method";
                if (rgPayment != null) {
                    int selectedId  = rgPayment.getCheckedRadioButtonId();
                    RadioButton rb = findViewById(selectedId);
                    if (rb != null) {
                        paymentMethod = rb.getText().toString();
                    }
                }
                
                Toast.makeText(this, "Order placed successfully via " + paymentMethod + "!", Toast.LENGTH_LONG).show();
                
                Intent intent = new Intent(this, OrderTrackingActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        }
    }
}
