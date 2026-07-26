package com.example.myapplication;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class RecommendedAdapter extends RecyclerView.Adapter<RecommendedAdapter.ViewHolder> {

    private final int[] images = {
            R.drawable.iron,
            R.drawable.bulk_wash,
            R.drawable.shoe_care,
            R.drawable.wash_iron,
            R.drawable.wash_fold
    };

    private final int[] names = {
            R.string.ironing,
            R.string.bulk_wash,
            R.string.shoe_care,
            R.string.wash_iron,
            R.string.wash_fold
    };

    private final int[] prices = {
            R.string.price_ironing,
            R.string.price_bulk_wash,
            R.string.price_shoe_care,
            R.string.price_wash_iron,
            R.string.price_wash_fold
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recommended, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        int index = position % images.length;
        holder.imageView.setImageResource(images[index]);
        holder.tvName.setText(names[index]);
        holder.tvPrice.setText(prices[index]);
        
        // Ensure color filter is clear for photos
        holder.imageView.clearColorFilter();

        // Navigate to Service Detail on click and pass both Name and Image
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ServiceDetailActivity.class);
            intent.putExtra("SERVICE_NAME", v.getContext().getString(names[index]));
            intent.putExtra("SERVICE_IMAGE", images[index]);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return images.length;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView tvName, tvPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.iv_recommended);
            tvName = itemView.findViewById(R.id.tv_service_name);
            tvPrice = itemView.findViewById(R.id.tv_service_price);
        }
    }
}
