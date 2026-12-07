package com.example.kopikita.data;

import com.example.kopikita.model.Order;

import java.util.ArrayList;
import java.util.List;

/**
 * Menyimpan daftar pesanan selama aplikasi berjalan (singleton, di memori).
 */
public final class OrderRepository {

    private static OrderRepository instance;
    private final List<Order> orders = new ArrayList<>();

    private OrderRepository() {
    }

    public static synchronized OrderRepository getInstance() {
        if (instance == null) {
            instance = new OrderRepository();
        }
        return instance;
    }

    public List<Order> getOrders() {
        return orders;
    }

    /** Pesanan terbaru diletakkan paling atas. */
    public void addOrder(Order order) {
        orders.add(0, order);
    }

    public void removeOrder(int position) {
        orders.remove(position);
    }
}
