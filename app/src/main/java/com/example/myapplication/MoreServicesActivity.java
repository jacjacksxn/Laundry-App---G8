package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class MoreServicesActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more_services);

        View btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Setup order buttons
        setupOrderButtons();
    }

    private void setupOrderButtons() {
        if (findViewById(R.id.btn_order_shoe) != null) {
            findViewById(R.id.btn_order_shoe).setOnClickListener(v -> startServiceDetail("Shoe Care"));
        }
        if (findViewById(R.id.btn_order_carpet) != null) {
            findViewById(R.id.btn_order_carpet).setOnClickListener(v -> startServiceDetail("Carpet Cleaning"));
        }
        if (findViewById(R.id.btn_order_curtain) != null) {
            findViewById(R.id.btn_order_curtain).setOnClickListener(v -> startServiceDetail("Curtain Cleaning"));
        }
    }

    private void startServiceDetail(String serviceName) {
        Intent intent = new Intent(this, ServiceDetailActivity.class);
        intent.putExtra("SERVICE_NAME", serviceName);
        startActivity(intent);
    }
}
