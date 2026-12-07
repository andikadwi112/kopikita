package com.example.kopikita.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kopikita.R;
import com.example.kopikita.adapter.OrderAdapter;
import com.example.kopikita.data.OrderRepository;
import com.example.kopikita.model.Order;

/**
 * Tab "Riwayat": daftar pesanan yang sudah dikonfirmasi.
 * Tombol titik tiga di tiap item memunculkan Popup Menu (Detail / Hapus).
 */
public class HistoryFragment extends Fragment implements OrderAdapter.OnMoreClickListener {

    private OrderAdapter adapter;
    private TextView tvEmpty;
    private final OrderRepository repository = OrderRepository.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvEmpty = view.findViewById(R.id.tv_empty);
        RecyclerView recyclerView = view.findViewById(R.id.recycler_history);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new OrderAdapter(repository.getOrders(), this);
        recyclerView.setAdapter(adapter);
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onResume() {
        super.onResume();
        // Pesanan baru ditambahkan dari OrderActivity, refresh saat tab tampil lagi
        adapter.notifyDataSetChanged();
        updateEmptyView();
    }

    private void updateEmptyView() {
        tvEmpty.setVisibility(repository.getOrders().isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onMoreClick(View anchor, int position) {
        if (position == RecyclerView.NO_POSITION) {
            return;
        }
        // POPUP MENU yang ditempelkan ke tombol titik tiga
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup_history, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.popup_detail) {
                showDetailDialog(repository.getOrders().get(position));
                return true;
            } else if (item.getItemId() == R.id.popup_delete) {
                confirmDelete(position);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void showDetailDialog(Order order) {
        new AlertDialog.Builder(requireContext())
                .setTitle(order.getCoffeeName())
                .setMessage(order.getSummary())
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    /** ALERT DIALOG dengan tombol positif & negatif sebelum menghapus. */
    private void confirmDelete(int position) {
        Order order = repository.getOrders().get(position);
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, order.getCustomerName()))
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    repository.removeOrder(position);
                    adapter.notifyItemRemoved(position);
                    adapter.notifyItemRangeChanged(position, repository.getOrders().size());
                    updateEmptyView();
                    Toast.makeText(requireContext(), R.string.order_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
