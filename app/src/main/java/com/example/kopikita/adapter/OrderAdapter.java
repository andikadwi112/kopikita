package com.example.kopikita.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kopikita.R;
import com.example.kopikita.model.Order;
import com.example.kopikita.util.PriceCalculator;

import java.util.List;

/**
 * Adapter RecyclerView untuk riwayat pesanan.
 */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    /** Dipanggil saat tombol titik tiga pada item ditekan. */
    public interface OnMoreClickListener {
        void onMoreClick(View anchor, int position);
    }

    private final List<Order> orders;
    private final OnMoreClickListener listener;

    public OrderAdapter(List<Order> orders, OnMoreClickListener listener) {
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.tvTitle.setText(holder.itemView.getContext().getString(
                R.string.order_item_title, order.getCoffeeName(), order.getQuantity()));
        holder.tvSubtitle.setText(holder.itemView.getContext().getString(
                R.string.order_item_subtitle, order.getCustomerName(),
                order.getPickupDate(), order.getPickupTime()));
        holder.tvTotal.setText(PriceCalculator.formatRupiah(order.getTotal()));
        holder.btnMore.setOnClickListener(v ->
                listener.onMoreClick(v, holder.getBindingAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvSubtitle;
        final TextView tvTotal;
        final ImageButton btnMore;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_order_title);
            tvSubtitle = itemView.findViewById(R.id.tv_order_subtitle);
            tvTotal = itemView.findViewById(R.id.tv_order_total);
            btnMore = itemView.findViewById(R.id.btn_more);
        }
    }
}
