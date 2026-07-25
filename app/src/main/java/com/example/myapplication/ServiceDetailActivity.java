package com.example.myapplication;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ServiceDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_detail);

        // UI References
        ImageView ivImage = findViewById(R.id.iv_service_image);
        TextView tvName = findViewById(R.id.tv_service_name);
        TextView tvPrice = findViewById(R.id.tv_service_price);
        TextView tvDesc = findViewById(R.id.tv_service_description);

        // Get Service Type from Intent
        String serviceType = getIntent().getStringExtra("SERVICE_TYPE");
        if (serviceType == null) serviceType = "WASH_FOLD";

        // Setup Content based on type
        setupServiceContent(serviceType, ivImage, tvName, tvPrice, tvDesc);

        // Back Button
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Add to Basket
        findViewById(R.id.btn_add_to_basket).setOnClickListener(v -> {
            Toast.makeText(this, "Added to basket successfully!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void setupServiceContent(String type, ImageView iv, TextView name, TextView price, TextView desc) {
        switch (type) {
            case "IRONING":
                name.setText("Professional Ironing");
                price.setText("$1.50 / item");
                desc.setText("Expert steam ironing service for all garment types. We ensure sharp creases and a wrinkle-free finish for your professional and casual wear.");
                iv.setImageResource(R.drawable.iron);
                break;
            case "WASH_IRON":
                name.setText("Wash & Iron");
                price.setText("$3.50 / kg");
                desc.setText("Comprehensive cleaning including deep washing and expert ironing. Perfect for office wear and special garments that need that extra touch.");
                iv.setImageResource(R.drawable.wash_iron);
                break;
            case "DRY_CLEAN":
                name.setText("Premium Dry Cleaning");
                price.setText("$5.00 / item");
                desc.setText("Specialized chemical cleaning process for delicate fabrics. Ideal for suits, silk dresses, and luxury garments that cannot be water washed.");
                iv.setImageResource(R.drawable.shoe_care); // Placeholder
                break;
            case "BULK_WASH":
                name.setText("Bulk Family Wash");
                price.setText("$12.00 / load");
                desc.setText("Cost-effective solution for large families. Includes washing and drying of up to 10kg of mixed everyday clothing.");
                iv.setImageResource(R.drawable.wash_fold);
                break;
            case "SHOE_CARE":
                name.setText("Deep Shoe Cleaning");
                price.setText("$8.00 / pair");
                desc.setText("Give your favorite sneakers or formal shoes a new life. We deep clean, deodorize, and polish to restore their original look.");
                iv.setImageResource(R.drawable.shoe_care);
                break;
            case "CURTAINS":
                name.setText("Curtain Refresh");
                price.setText("$15.00 / set");
                desc.setText("Specialized handling for heavy drapery. We remove dust, allergens, and odors while preserving the fabric's integrity and color.");
                iv.setImageResource(R.drawable.bulk_wash);
                break;
            case "CARPETS":
                name.setText("Carpet Deep Clean");
                price.setText("$25.00 / rug");
                desc.setText("High-pressure steam cleaning for area rugs and carpets. Effectively removes deep-seated dirt and tough stains.");
                iv.setImageResource(R.drawable.iron); // Placeholder
                break;
            case "WASH_FOLD":
            default:
                name.setText("Wash & Fold");
                price.setText("$2.00 / kg");
                desc.setText("Everyday laundry solution. We wash, dry, and neatly fold your clothes so they are ready to go straight back into your wardrobe.");
                iv.setImageResource(R.drawable.wash_fold);
                break;
        }
    }
}
