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

        // Back Button
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Setup Clicks for Additional Services
        setupClick(R.id.service_bulk, "BULK_WASH");
        setupClick(R.id.service_shoes, "SHOE_CARE");
        setupClick(R.id.service_curtains, "CURTAINS");
        setupClick(R.id.service_carpet, "CARPETS");
    }

    private void setupClick(int id, String type) {
        View v = findViewById(id);
        if (v != null) {
            v.setOnClickListener(view -> {
                Intent intent = new Intent(this, ServiceDetailActivity.class);
                intent.putExtra("SERVICE_TYPE", type);
                startActivity(intent);
            });
        }
    }
}
