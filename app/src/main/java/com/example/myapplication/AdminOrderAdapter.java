package com.example.myapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.ViewHolder> {

    private List<Order> orderList;
    private final OnOrderActionListener listener;

    public interface OnOrderActionListener {
        void onEdit(Order order);
        void onDelete(Order order);
        void onAdvance(Order order);
        void onReject(Order order);
        void onMessage(Order order);
    }

    public AdminOrderAdapter(List<Order> orderList, OnOrderActionListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_order, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.tvName.setText(order.getServiceName());
        holder.tvCustomer.setText("Customer: " + order.getUsername());
        holder.tvPrice.setText(String.format(Locale.US, "GH₵ %.2f", order.getPrice()));
        holder.tvStatus.setText(order.getStatus());

        // Status Styling & Advance Button Text
        String status = order.getStatus();
        if (status == null) status = "Pending";
        String statusLower = status.toLowerCase();

        if (statusLower.contains("pending")) {
            holder.statusChip.setCardBackgroundColor(Color.parseColor("#FEF3C7")); // Yellow
            holder.tvStatus.setTextColor(Color.parseColor("#B45309"));
            holder.btnAdvance.setText("Approve");
        } else if (statusLower.contains("wash") || statusLower.contains("process")) {
            holder.statusChip.setCardBackgroundColor(Color.parseColor("#E0F2FE")); // Blue
            holder.tvStatus.setTextColor(Color.parseColor("#0284C7"));
            holder.btnAdvance.setText("Ready");
        } else if (statusLower.contains("ready")) {
            holder.statusChip.setCardBackgroundColor(Color.parseColor("#DCFCE7")); // Green
            holder.tvStatus.setTextColor(Color.parseColor("#16A34A"));
            holder.btnAdvance.setText("Deliver");
        } else if (statusLower.contains("deliver") || statusLower.contains("complete")) {
            holder.statusChip.setCardBackgroundColor(Color.parseColor("#F1F5F9")); // Gray
            holder.tvStatus.setTextColor(Color.parseColor("#475569"));
            holder.btnAdvance.setText("Archived");
            holder.btnAdvance.setEnabled(false);
        } else if (statusLower.contains("reject") || statusLower.contains("cancel")) {
            holder.statusChip.setCardBackgroundColor(Color.parseColor("#FEE2E2")); // Red
            holder.tvStatus.setTextColor(Color.parseColor("#DC2626"));
            holder.btnAdvance.setVisibility(View.GONE);
        }

        // Icon
        String service = order.getServiceName().toLowerCase();
        if (service.contains("iron")) {
            holder.ivIcon.setImageResource(R.drawable.baseline_iron_24);
        } else if (service.contains("dry")) {
            holder.ivIcon.setImageResource(R.drawable.baseline_dry_cleaning_24);
        } else {
            holder.ivIcon.setImageResource(R.drawable.baseline_local_laundry_service_24);
        }

        // Action Listeners
        holder.btnAdvance.setOnClickListener(v -> listener.onAdvance(order));
        holder.btnReject.setOnClickListener(v -> listener.onReject(order));
        holder.btnMessage.setOnClickListener(v -> listener.onMessage(order));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(order));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(order));
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public void updateList(List<Order> newList) {
        this.orderList = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvStatus, tvCustomer;
        ImageView ivIcon;
        Button btnAdvance;
        MaterialCardView statusChip, btnReject, btnEdit, btnDelete, btnMessage;

        ViewHolder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tv_service_name);
            tvCustomer = v.findViewById(R.id.tv_customer_name);
            tvPrice = v.findViewById(R.id.tv_price);
            tvStatus = v.findViewById(R.id.tv_status);
            ivIcon = v.findViewById(R.id.iv_service_icon);
            statusChip = v.findViewById(R.id.status_chip);
            btnAdvance = v.findViewById(R.id.btn_next_phase);
            btnReject = v.findViewById(R.id.btn_reject);
            btnMessage = v.findViewById(R.id.btn_message);
            btnEdit = v.findViewById(R.id.btn_edit);
            btnDelete = v.findViewById(R.id.btn_delete);
        }
    }
}
