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

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        setupClick(R.id.service_bulk, "Bulk Family Wash", "WASH_FOLD");
        setupClick(R.id.service_shoes, "Shoe Restoration", "DRY_CLEAN");
        setupClick(R.id.service_curtains, "Curtain Refresh", "DRY_CLEAN");
        setupClick(R.id.service_carpet, "Carpet Deep Clean", "IRONING");
        setupClick(R.id.service_leather, "Leather Care", "DRY_CLEAN");
        setupClick(R.id.service_duvet, "Duvet Cleaning", "WASH_FOLD");
        setupClick(R.id.service_ironing_only, "Express Ironing", "IRONING");
        setupClick(R.id.service_stains, "Stain Removal", "WASH_IRON");
    }

    private void setupClick(int id, String name, String type) {
        View v = findViewById(id);
        if (v != null) {
            v.setOnClickListener(view -> {
                Intent intent = new Intent(this, ServiceDetailActivity.class);
                intent.putExtra("SERVICE_NAME", name);
                intent.putExtra("SERVICE_TYPE", type);
                startActivity(intent);
            });
        }
    }
}
