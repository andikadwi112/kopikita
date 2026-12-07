package com.example.kopikita.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kopikita.R;
import com.example.kopikita.model.Coffee;
import com.example.kopikita.util.PriceCalculator;

import java.util.List;

/**
 * Adapter RecyclerView untuk daftar menu kopi (Pertemuan 5 part 3 - RecyclerView).
 * Adapter menjembatani DATA (List<Coffee>) dengan VIEW (item_coffee.xml).
 */
public class CoffeeAdapter extends RecyclerView.Adapter<CoffeeAdapter.CoffeeViewHolder> {

    /** Callback ke Fragment saat item diklik atau ditekan lama. */
    public interface OnCoffeeClickListener {
        void onCoffeeClick(Coffee coffee);

        boolean onCoffeeLongClick(Coffee coffee);
    }

    private final List<Coffee> coffees;
    private final OnCoffeeClickListener listener;

    public CoffeeAdapter(List<Coffee> coffees, OnCoffeeClickListener listener) {
        this.coffees = coffees;
        this.listener = listener;
    }

    /** 1. Membuat ViewHolder baru dengan meng-inflate layout item. */
    @NonNull
    @Override
    public CoffeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_coffee, parent, false);
        return new CoffeeViewHolder(itemView);
    }

    /** 2. Mengisi data ke ViewHolder sesuai posisi. */
    @Override
    public void onBindViewHolder(@NonNull CoffeeViewHolder holder, int position) {
        holder.bind(coffees.get(position));
    }

    /** 3. Jumlah item yang ditampilkan. */
    @Override
    public int getItemCount() {
        return coffees.size();
    }

    /** ViewHolder menyimpan referensi view untuk satu item agar tidak findViewById berulang. */
    class CoffeeViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imgCoffee;
        private final ImageView imgFavorite;
        private final TextView tvName;
        private final TextView tvDescription;
        private final TextView tvPrice;

        CoffeeViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCoffee = itemView.findViewById(R.id.img_coffee);
            imgFavorite = itemView.findViewById(R.id.img_favorite);
            tvName = itemView.findViewById(R.id.tv_name);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvPrice = itemView.findViewById(R.id.tv_price);
        }

        void bind(Coffee coffee) {
            tvName.setText(coffee.getName());
            tvDescription.setText(coffee.getDescription());
            tvPrice.setText(PriceCalculator.formatRupiah(coffee.getPrice()));
            imgCoffee.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(itemView.getContext(), coffee.getColorRes())));
            imgFavorite.setVisibility(coffee.isFavorite() ? View.VISIBLE : View.GONE);

            itemView.setOnClickListener(v -> listener.onCoffeeClick(coffee));
            itemView.setOnLongClickListener(v -> listener.onCoffeeLongClick(coffee));
        }
    }
}
