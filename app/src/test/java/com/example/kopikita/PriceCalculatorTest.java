package com.example.kopikita;

import static org.junit.Assert.assertEquals;

import com.example.kopikita.util.PriceCalculator;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Local unit test (JUnit 4) untuk logika harga - Pertemuan 4 (3.2 App testing).
 * Jalankan: klik kanan file ini > Run 'PriceCalculatorTest'.
 * Tidak butuh emulator karena berjalan di JVM komputer.
 */
public class PriceCalculatorTest {

    private PriceCalculator calculator;

    /** Dijalankan sebelum SETIAP test. */
    @Before
    public void setUp() {
        calculator = new PriceCalculator();
    }

    /** Dijalankan sesudah SETIAP test. */
    @After
    public void tearDown() {
        calculator = null;
    }

    @Test
    public void unitPrice_regularTanpaTopping_samaDenganHargaDasar() {
        assertEquals(22000, calculator.unitPrice(22000, false, 0));
    }

    @Test
    public void unitPrice_largeDenganDuaTopping() {
        // 22.000 + 5.000 (large) + 2 x 3.000 (topping) = 33.000
        assertEquals(33000, calculator.unitPrice(22000, true, 2));
    }

    @Test
    public void total_kurangDariLimaCup_tanpaDiskon() {
        assertEquals(60000.0, calculator.total(20000, false, 0, 3), 0.0005);
    }

    @Test
    public void total_limaCup_dapatDiskonSepuluhPersen() {
        // 33.000 x 5 = 165.000, diskon 10% = 148.500
        // Hasil perkalian double bisa 148499.99999999997, makanya pakai delta.
        assertEquals(148500.0, calculator.total(22000, true, 2, 5), 0.0005);
    }

    @Test
    public void total_jumlahNol_hasilNol() {
        assertEquals(0.0, calculator.total(22000, false, 0, 0), 0.0005);
    }

    @Test
    public void formatRupiah_memakaiTitikSebagaiPemisahRibuan() {
        assertEquals("Rp 148.500", PriceCalculator.formatRupiah(148500));
        assertEquals("Rp 15.000", PriceCalculator.formatRupiah(15000));
    }
}
