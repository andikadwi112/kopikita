package com.example.kopikita.model;

import java.io.Serializable;
import java.util.List;

/**
 * Model data satu pesanan. Implements Serializable supaya objeknya
 * bisa dikirim antar Activity lewat Intent extras.
 */
public class Order implements Serializable {

    private final String customerName;
    private final String phone;
    private final String coffeeName;
    private final boolean large;
    private final boolean iced;
    private final List<String> toppings;
    private final String sugarLevel;
    private final int quantity;
    private final String pickupDate;
    private final String pickupTime;
    private final String notes;
    private final double total;
    private String paymentMethod;

    public Order(String customerName, String phone, String coffeeName, boolean large,
                 boolean iced, List<String> toppings, String sugarLevel, int quantity,
                 String pickupDate, String pickupTime, String notes, double total) {
        this.customerName = customerName;
        this.phone = phone;
        this.coffeeName = coffeeName;
        this.large = large;
        this.iced = iced;
        this.toppings = toppings;
        this.sugarLevel = sugarLevel;
        this.quantity = quantity;
        this.pickupDate = pickupDate;
        this.pickupTime = pickupTime;
        this.notes = notes;
        this.total = total;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCoffeeName() {
        return coffeeName;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getPickupDate() {
        return pickupDate;
    }

    public String getPickupTime() {
        return pickupTime;
    }

    public double getTotal() {
        return total;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Ringkasan pesanan dalam bentuk teks, dipakai di layar konfirmasi dan dialog detail.
     */
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Nama    : ").append(customerName).append('\n');
        sb.append("No. HP  : ").append(phone).append('\n');
        sb.append("Kopi    : ").append(coffeeName)
                .append(" (").append(large ? "Large" : "Regular")
                .append(", ").append(iced ? "Es" : "Panas").append(")\n");
        sb.append("Topping : ").append(toppings.isEmpty() ? "-" : String.join(", ", toppings)).append('\n');
        sb.append("Gula    : ").append(sugarLevel).append('\n');
        sb.append("Jumlah  : ").append(quantity).append(" cup\n");
        sb.append("Ambil   : ").append(pickupDate).append(' ').append(pickupTime).append('\n');
        sb.append("Catatan : ").append(notes.isEmpty() ? "-" : notes);
        if (paymentMethod != null) {
            sb.append("\nBayar   : ").append(paymentMethod);
        }
        return sb.toString();
    }
}
