package com.example.kopikita.fragment;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kopikita.DetailActivity;
import com.example.kopikita.R;
import com.example.kopikita.adapter.CoffeeAdapter;
import com.example.kopikita.data.CoffeeData;
import com.example.kopikita.model.Coffee;
import com.example.kopikita.util.IntentHelper;
import com.example.kopikita.util.PriceCalculator;

/**
 * Tab "Menu": menampilkan daftar kopi dengan RecyclerView.
 * - Klik item      -> explicit intent ke DetailActivity (descendant navigation)
 * - Tekan lama item -> Contextual Action Bar (ActionMode)
 */
public class MenuFragment extends Fragment implements CoffeeAdapter.OnCoffeeClickListener {

    private CoffeeAdapter adapter;
    private ActionMode actionMode;
    private Coffee selectedCoffee;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RecyclerView recyclerView = view.findViewById(R.id.recycler_menu);
        // LayoutManager menentukan susunan item (vertikal seperti list)
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CoffeeAdapter(CoffeeData.getCoffees(), this);
        recyclerView.setAdapter(adapter);
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onResume() {
        super.onResume();
        // Status favorit bisa berubah dari DetailActivity, jadi refresh saat kembali
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onPause() {
        super.onPause();
        // Tutup action bar kontekstual saat pindah tab / layar
        if (actionMode != null) {
            actionMode.finish();
        }
    }

    @Override
    public void onCoffeeClick(Coffee coffee) {
        // EXPLICIT INTENT + EXTRA: kirim id kopi ke DetailActivity
        Intent intent = new Intent(requireContext(), DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_COFFEE_ID, coffee.getId());
        startActivity(intent);
    }

    @Override
    public boolean onCoffeeLongClick(Coffee coffee) {
        if (actionMode != null) {
            return false;
        }
        selectedCoffee = coffee;
        actionMode = ((AppCompatActivity) requireActivity()).startSupportActionMode(actionModeCallback);
        if (actionMode != null) {
            actionMode.setTitle(coffee.getName());
        }
        return true;
    }

    /** Callback siklus hidup ActionMode (contextual action bar). */
    private final ActionMode.Callback actionModeCallback = new ActionMode.Callback() {

        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            mode.getMenuInflater().inflate(R.menu.menu_contextual, menu);
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false;
        }

        @SuppressLint("NotifyDataSetChanged")
        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            int id = item.getItemId();
            if (id == R.id.cab_favorite) {
                selectedCoffee.setFavorite(!selectedCoffee.isFavorite());
                adapter.notifyDataSetChanged();
                int message = selectedCoffee.isFavorite()
                        ? R.string.favorite_added : R.string.favorite_removed;
                Toast.makeText(requireContext(), getString(message, selectedCoffee.getName()),
                        Toast.LENGTH_SHORT).show();
                mode.finish();
                return true;
            } else if (id == R.id.cab_share) {
                IntentHelper.shareText(requireContext(), getString(R.string.share_coffee_text,
                        selectedCoffee.getName(),
                        PriceCalculator.formatRupiah(selectedCoffee.getPrice())));
                mode.finish();
                return true;
            }
            return false;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            actionMode = null;
        }
    };
}
