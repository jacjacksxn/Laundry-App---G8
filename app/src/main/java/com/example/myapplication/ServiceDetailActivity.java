package com.example.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ServiceDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_detail);

        // Back navigation
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Get data from intent
        String serviceName = getIntent().getStringExtra("SERVICE_NAME");
        int imageRes = getIntent().getIntExtra("SERVICE_IMAGE", R.drawable.washly_ui);

        // Update UI with dynamic data
        TextView tvDetailName = findViewById(R.id.tv_detail_name);
        ImageView ivIllustration = findViewById(R.id.iv_illustration);

        if (serviceName != null) {
            tvDetailName.setText(serviceName);
        }
        if (ivIllustration != null) {
            ivIllustration.setImageResource(imageRes);
        }

        // Call Button Intent
        View btnCall = findViewById(R.id.btn_call);
        if (btnCall != null) {
            btnCall.setOnClickListener(this::onCallClick);
        }

        // WhatsApp Button Intent
        View btnWhatsapp = findViewById(R.id.btn_whatsapp);
        if (btnWhatsapp != null) {
            btnWhatsapp.setOnClickListener(this::onMessageClick);
        }

        // Confirm action - Pass details to Basket
        Button btnContinue = findViewById(R.id.btnContinue);
        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> {
                Intent intent = new Intent(this, BasketActivity.class);
                intent.putExtra("SERVICE_NAME", serviceName != null ? serviceName : "Washly Service");
                
                // Determine prices based on service name
                String name = serviceName != null ? serviceName.toLowerCase() : "";
                if (name.contains("ironing") || name.contains("iron only")) {
                    intent.putExtra("SERVICE_PRICE", "GHS 10.00");
                    intent.putExtra("TOTAL_PRICE", "GHS 15.00");
                } else if (name.contains("bulk")) {
                    intent.putExtra("SERVICE_PRICE", "GHS 50.00");
                    intent.putExtra("TOTAL_PRICE", "GHS 55.00");
                } else if (name.contains("dry")) {
                    intent.putExtra("SERVICE_PRICE", "GHS 30.00");
                    intent.putExtra("TOTAL_PRICE", "GHS 35.00");
                } else if (name.contains("shoe")) {
                    intent.putExtra("SERVICE_PRICE", "GHS 20.00");
                    intent.putExtra("TOTAL_PRICE", "GHS 25.00");
                } else {
                    // Default for Wash & Fold, Wash & Iron etc.
                    intent.putExtra("SERVICE_PRICE", "GHS 25.00");
                    intent.putExtra("TOTAL_PRICE", "GHS 30.00");
                }
                startActivity(intent);
            });
        }
    }

    public void onCallClick(View v) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:+23354257676223"));
        startActivity(intent);
    }

    public void onMessageClick(View v) {
        String phoneNumber = "23354257676223"; // No + for WhatsApp URI
        String url = "https://api.whatsapp.com/send?phone=" + phoneNumber;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setData(Uri.parse(url));
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
        }
    }
}
