package com.example.kopikita.model;

import androidx.annotation.ColorRes;

/**
 * Model data satu menu kopi.
 */
public class Coffee {

    private final int id;
    private final String name;
    private final String description;
    private final int price;
    @ColorRes
    private final int colorRes;
    private boolean favorite;

    public Coffee(int id, String name, String description, int price, @ColorRes int colorRes) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.colorRes = colorRes;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getPrice() {
        return price;
    }

    @ColorRes
    public int getColorRes() {
        return colorRes;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }
}
