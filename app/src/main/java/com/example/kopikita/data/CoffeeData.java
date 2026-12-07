package com.example.kopikita.data;

import com.example.kopikita.R;
import com.example.kopikita.model.Coffee;

import java.util.ArrayList;
import java.util.List;

/**
 * Sumber data menu kopi (data statis di memori).
 */
public final class CoffeeData {

    private static final List<Coffee> COFFEES = new ArrayList<>();

    static {
        COFFEES.add(new Coffee(1, "Espresso",
                "Satu shot kopi pekat dari biji arabika Gayo. Rasa kuat dengan aroma cokelat dan karamel.",
                15000, R.color.espresso));
        COFFEES.add(new Coffee(2, "Americano",
                "Espresso yang dipadukan dengan air panas. Ringan, segar, dan cocok untuk menemani belajar.",
                18000, R.color.americano));
        COFFEES.add(new Coffee(3, "Cappuccino",
                "Espresso, susu panas, dan busa susu tebal dengan taburan bubuk cokelat di atasnya.",
                22000, R.color.cappuccino));
        COFFEES.add(new Coffee(4, "Caffe Latte",
                "Espresso dengan banyak susu dan sedikit busa. Lembut dan creamy.",
                24000, R.color.latte));
        COFFEES.add(new Coffee(5, "Kopi Susu Gula Aren",
                "Kopi susu kekinian dengan manis alami gula aren asli. Paling laris di KopiKita!",
                20000, R.color.gula_aren));
        COFFEES.add(new Coffee(6, "Mocha",
                "Perpaduan espresso, cokelat, dan susu. Pilihan tepat untuk pencinta cokelat.",
                25000, R.color.mocha));
    }

    private CoffeeData() {
    }

    public static List<Coffee> getCoffees() {
        return COFFEES;
    }

    /** Mencari kopi berdasarkan id, mengembalikan null jika tidak ada. */
    public static Coffee findById(int id) {
        for (Coffee coffee : COFFEES) {
            if (coffee.getId() == id) {
                return coffee;
            }
        }
        return null;
    }

    /** Posisi kopi di dalam list (untuk Spinner), 0 jika tidak ditemukan. */
    public static int indexOf(int id) {
        for (int i = 0; i < COFFEES.size(); i++) {
            if (COFFEES.get(i).getId() == id) {
                return i;
            }
        }
        return 0;
    }
}
