package com.example.kopikita.util;

import java.util.Locale;

/**
 * Logika perhitungan harga. Sengaja dibuat tanpa dependensi Android
 * supaya bisa diuji dengan local unit test (JUnit) - Pertemuan 4.
 */
public class PriceCalculator {

    public static final int LARGE_EXTRA = 5000;
    public static final int TOPPING_PRICE = 3000;
    public static final int MIN_QTY_FOR_DISCOUNT = 5;
    public static final double DISCOUNT_RATE = 0.10;

    /** Harga satu cup = harga dasar + biaya ukuran large + biaya topping. */
    public int unitPrice(int basePrice, boolean large, int toppingCount) {
        int price = basePrice + toppingCount * TOPPING_PRICE;
        if (large) {
            price += LARGE_EXTRA;
        }
        return price;
    }

    /** Total = harga satuan x jumlah, diskon 10% jika membeli minimal 5 cup. */
    public double total(int basePrice, boolean large, int toppingCount, int quantity) {
        if (quantity <= 0) {
            return 0;
        }
        double subtotal = (double) unitPrice(basePrice, large, toppingCount) * quantity;
        if (quantity >= MIN_QTY_FOR_DISCOUNT) {
            subtotal -= subtotal * DISCOUNT_RATE;
        }
        return subtotal;
    }

    /** Format angka ke Rupiah, contoh 22000 -> "Rp 22.000". */
    public static String formatRupiah(double amount) {
        return "Rp " + String.format(Locale.US, "%,.0f", amount).replace(',', '.');
    }
}
