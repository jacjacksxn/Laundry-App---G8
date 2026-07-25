package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ServiceDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_detail);

        // Get Service Name from Intent
        String serviceName = getIntent().getStringExtra("SERVICE_NAME");
        if (serviceName == null) serviceName = "Laundry Service";

        TextView tvName = findViewById(R.id.tv_detail_name);
        if (tvName != null) {
            tvName.setText(serviceName);
        }

        // Back navigation
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Confirm action
        if (findViewById(R.id.btnContinue) != null) {
            findViewById(R.id.btnContinue).setOnClickListener(v -> {
                startActivity(new Intent(this, BasketActivity.class));
            });
        }

    }
}
