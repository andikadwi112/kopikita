package com.example.kopikita;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.IntentCompat;

import com.example.kopikita.model.Order;
import com.example.kopikita.util.PriceCalculator;

/**
 * Layar konfirmasi.
 * - Menerima objek Order dari OrderActivity (intent extra)
 * - MENGEMBALIKAN data (metode pembayaran) ke OrderActivity dengan setResult()
 */
public class ConfirmActivity extends AppCompatActivity {

    public static final String EXTRA_ORDER = "com.example.kopikita.extra.ORDER";
    public static final String EXTRA_PAYMENT = "com.example.kopikita.extra.PAYMENT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        Order order = IntentCompat.getSerializableExtra(getIntent(), EXTRA_ORDER, Order.class);
        if (order == null) {
            finish();
            return;
        }

        TextView tvSummary = findViewById(R.id.tv_summary);
        TextView tvTotal = findViewById(R.id.tv_total);
        RadioGroup rgPayment = findViewById(R.id.rg_payment);
        Button btnEdit = findViewById(R.id.btn_edit);
        Button btnConfirm = findViewById(R.id.btn_confirm);

        tvSummary.setText(order.getSummary());
        tvTotal.setText(getString(R.string.total_label, PriceCalculator.formatRupiah(order.getTotal())));

        // Ubah: kembali tanpa data (RESULT_CANCELED)
        btnEdit.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        // Konfirmasi: kirim balasan berisi metode pembayaran (RESULT_OK)
        btnConfirm.setOnClickListener(v -> {
            RadioButton selected = findViewById(rgPayment.getCheckedRadioButtonId());
            Intent replyIntent = new Intent();
            replyIntent.putExtra(EXTRA_PAYMENT, selected.getText().toString());
            setResult(RESULT_OK, replyIntent);
            finish();
        });
    }
}
