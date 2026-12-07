package com.example.kopikita;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

import com.example.kopikita.data.CoffeeData;
import com.example.kopikita.data.OrderRepository;
import com.example.kopikita.fragment.DatePickerFragment;
import com.example.kopikita.fragment.TimePickerFragment;
import com.example.kopikita.model.Coffee;
import com.example.kopikita.model.Order;
import com.example.kopikita.util.PriceCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Form pemesanan - berisi hampir semua INPUT CONTROL (Pertemuan 5 part 1):
 * EditText, Spinner, RadioButton, CheckBox, Switch, SeekBar, Button (android:onClick),
 * Date/Time Picker. Juga contoh:
 * - Menyimpan state saat rotasi layar (onSaveInstanceState)
 * - Mengirim data ke ConfirmActivity dan MENERIMA BALASAN (activity result)
 * - Menerima implicit intent ACTION_SEND dari aplikasi lain
 * - Mengubah perilaku tombol Back
 */
public class OrderActivity extends AppCompatActivity {

    private static final String TAG = "OrderActivity";
    public static final String EXTRA_COFFEE_ID = "com.example.kopikita.extra.ORDER_COFFEE_ID";

    // Key untuk Bundle instance state
    private static final String STATE_QUANTITY = "state_quantity";
    private static final String STATE_DATE = "state_date";
    private static final String STATE_TIME = "state_time";

    private static final int MAX_QUANTITY = 20;

    private EditText etName;
    private EditText etPhone;
    private EditText etNotes;
    private Spinner spCoffee;
    private RadioGroup rgSize;
    private CheckBox cbShot;
    private CheckBox cbCream;
    private CheckBox cbBoba;
    private SwitchCompat swIced;
    private SeekBar sbSugar;
    private TextView tvSugar;
    private TextView tvQuantity;
    private TextView tvPickup;
    private TextView tvTotal;

    private final PriceCalculator calculator = new PriceCalculator();
    private final List<Coffee> coffees = CoffeeData.getCoffees();
    private String[] sugarLevels;
    private int quantity = 1;
    private String pickupDate;
    private String pickupTime;

    /**
     * Pengganti startActivityForResult() + onActivityResult() (versi modern AndroidX).
     * Callback ini dipanggil saat ConfirmActivity selesai (finish) dan mengirim hasil.
     */
    private final ActivityResultLauncher<Intent> confirmLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String payment = result.getData().getStringExtra(ConfirmActivity.EXTRA_PAYMENT);
                    Log.d(TAG, "Pesanan dikonfirmasi, pembayaran: " + payment);
                    saveOrder(payment);
                } else {
                    Log.d(TAG, "Pesanan belum dikonfirmasi (RESULT_CANCELED)");
                    Toast.makeText(this, R.string.order_edit, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        bindViews();
        sugarLevels = getResources().getStringArray(R.array.sugar_levels);
        setupCoffeeSpinner();
        setupListeners();

        if (savedInstanceState != null) {
            // Kembalikan state setelah rotasi layar / configuration change
            quantity = savedInstanceState.getInt(STATE_QUANTITY, 1);
            pickupDate = savedInstanceState.getString(STATE_DATE);
            pickupTime = savedInstanceState.getString(STATE_TIME);
        } else {
            handleIncomingIntent(getIntent());
        }

        tvQuantity.setText(String.valueOf(quantity));
        tvSugar.setText(sugarLevels[sbSugar.getProgress()]);
        updatePickupLabel();
        updateTotal();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isFormDirty()) {
                    showDiscardDialog();
                } else {
                    finish();
                }
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // EditText, CheckBox, dll yang punya id disimpan otomatis oleh sistem.
        // Variabel biasa harus kita simpan sendiri:
        outState.putInt(STATE_QUANTITY, quantity);
        outState.putString(STATE_DATE, pickupDate);
        outState.putString(STATE_TIME, pickupTime);
    }

    private void bindViews() {
        etName = findViewById(R.id.et_name);
        etPhone = findViewById(R.id.et_phone);
        etNotes = findViewById(R.id.et_notes);
        spCoffee = findViewById(R.id.sp_coffee);
        rgSize = findViewById(R.id.rg_size);
        cbShot = findViewById(R.id.cb_shot);
        cbCream = findViewById(R.id.cb_cream);
        cbBoba = findViewById(R.id.cb_boba);
        swIced = findViewById(R.id.sw_iced);
        sbSugar = findViewById(R.id.sb_sugar);
        tvSugar = findViewById(R.id.tv_sugar);
        tvQuantity = findViewById(R.id.tv_qty);
        tvPickup = findViewById(R.id.tv_pickup);
        tvTotal = findViewById(R.id.tv_total);
    }

    /** Mengisi Spinner dengan nama-nama kopi memakai ArrayAdapter. */
    private void setupCoffeeSpinner() {
        List<String> names = new ArrayList<>();
        for (Coffee coffee : coffees) {
            names.add(coffee.getName() + " - " + PriceCalculator.formatRupiah(coffee.getPrice()));
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCoffee.setAdapter(adapter);
    }

    private void setupListeners() {
        spCoffee.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateTotal();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        rgSize.setOnCheckedChangeListener((group, checkedId) -> updateTotal());
        cbShot.setOnCheckedChangeListener((button, isChecked) -> updateTotal());
        cbCream.setOnCheckedChangeListener((button, isChecked) -> updateTotal());
        cbBoba.setOnCheckedChangeListener((button, isChecked) -> updateTotal());

        sbSugar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvSugar.setText(sugarLevels[progress]);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // Hapus pesan error begitu pengguna mulai mengetik
        etName.addTextChangedListener(new SimpleTextWatcher(etName));
        etPhone.addTextChangedListener(new SimpleTextWatcher(etPhone));

        Button btnNext = findViewById(R.id.btn_next);
        btnNext.setOnClickListener(v -> goToConfirm());
    }

    /**
     * Membaca intent yang membuka activity ini:
     * - dari aplikasi sendiri: membawa EXTRA_COFFEE_ID
     * - dari aplikasi lain: implicit intent ACTION_SEND berisi teks
     */
    private void handleIncomingIntent(Intent intent) {
        int coffeeId = intent.getIntExtra(EXTRA_COFFEE_ID, -1);
        if (coffeeId != -1) {
            spCoffee.setSelection(CoffeeData.indexOf(coffeeId));
        }

        if (Intent.ACTION_SEND.equals(intent.getAction()) && "text/plain".equals(intent.getType())) {
            String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
            if (sharedText != null) {
                etNotes.setText(sharedText);
                Toast.makeText(this, R.string.notes_received, Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ===================== HANDLER android:onClick DI XML =====================

    public void increaseQuantity(View view) {
        if (quantity >= MAX_QUANTITY) {
            Toast.makeText(this, R.string.qty_max, Toast.LENGTH_SHORT).show();
            return;
        }
        quantity++;
        tvQuantity.setText(String.valueOf(quantity));
        updateTotal();
    }

    public void decreaseQuantity(View view) {
        if (quantity <= 1) {
            Toast.makeText(this, R.string.qty_min, Toast.LENGTH_SHORT).show();
            return;
        }
        quantity--;
        tvQuantity.setText(String.valueOf(quantity));
        updateTotal();
    }

    public void showDatePicker(View view) {
        new DatePickerFragment().show(getSupportFragmentManager(), "datePicker");
    }

    public void showTimePicker(View view) {
        new TimePickerFragment().show(getSupportFragmentManager(), "timePicker");
    }

    // ===================== HASIL DARI PICKER =====================

    /** Dipanggil oleh DatePickerFragment. Bulan dimulai dari 0, jadi +1. */
    public void processDatePickerResult(int year, int month, int day) {
        pickupDate = String.format(Locale.US, "%02d/%02d/%04d", day, month + 1, year);
        updatePickupLabel();
    }

    /** Dipanggil oleh TimePickerFragment. */
    public void processTimePickerResult(int hour, int minute) {
        pickupTime = String.format(Locale.US, "%02d:%02d", hour, minute);
        updatePickupLabel();
    }

    private void updatePickupLabel() {
        if (pickupDate == null && pickupTime == null) {
            tvPickup.setText(R.string.pickup_not_set);
            return;
        }
        String date = pickupDate != null ? pickupDate : "--/--/----";
        String time = pickupTime != null ? pickupTime : "--:--";
        tvPickup.setText(date + "  •  " + time);
    }

    // ===================== HITUNG HARGA =====================

    private Coffee getSelectedCoffee() {
        return coffees.get(spCoffee.getSelectedItemPosition());
    }

    private List<String> getSelectedToppings() {
        List<String> toppings = new ArrayList<>();
        if (cbShot.isChecked()) toppings.add(getString(R.string.topping_shot));
        if (cbCream.isChecked()) toppings.add(getString(R.string.topping_cream));
        if (cbBoba.isChecked()) toppings.add(getString(R.string.topping_boba));
        return toppings;
    }

    private boolean isLarge() {
        return rgSize.getCheckedRadioButtonId() == R.id.rb_large;
    }

    private double calculateTotal() {
        return calculator.total(getSelectedCoffee().getPrice(), isLarge(),
                getSelectedToppings().size(), quantity);
    }

    private void updateTotal() {
        double total = calculateTotal();
        // Log.d untuk debugging nilai total di Logcat (Pertemuan 4)
        Log.d(TAG, "updateTotal: qty=" + quantity + ", total=" + total);
        tvTotal.setText(getString(R.string.total_label, PriceCalculator.formatRupiah(total)));
    }

    // ===================== VALIDASI & PINDAH KE KONFIRMASI =====================

    private boolean validateForm() {
        boolean valid = true;
        if (etName.getText().toString().trim().isEmpty()) {
            etName.setError(getString(R.string.error_name));
            etName.requestFocus();
            valid = false;
        }
        if (etPhone.getText().toString().trim().length() < 10) {
            etPhone.setError(getString(R.string.error_phone));
            if (valid) {
                etPhone.requestFocus();
            }
            valid = false;
        }
        if (valid && (pickupDate == null || pickupTime == null)) {
            Toast.makeText(this, R.string.error_pickup, Toast.LENGTH_SHORT).show();
            valid = false;
        }
        return valid;
    }

    private Order buildOrder() {
        return new Order(
                etName.getText().toString().trim(),
                etPhone.getText().toString().trim(),
                getSelectedCoffee().getName(),
                isLarge(),
                swIced.isChecked(),
                new ArrayList<>(getSelectedToppings()),
                sugarLevels[sbSugar.getProgress()],
                quantity,
                pickupDate,
                pickupTime,
                etNotes.getText().toString().trim(),
                calculateTotal());
    }

    private void goToConfirm() {
        if (!validateForm()) {
            return;
        }
        // Kirim objek Order (Serializable) sebagai extra, lalu tunggu balasan
        Intent intent = new Intent(this, ConfirmActivity.class);
        intent.putExtra(ConfirmActivity.EXTRA_ORDER, buildOrder());
        confirmLauncher.launch(intent);
    }

    private void saveOrder(String paymentMethod) {
        Order order = buildOrder();
        order.setPaymentMethod(paymentMethod);
        OrderRepository.getInstance().addOrder(order);
        Toast.makeText(this, getString(R.string.order_saved, paymentMethod), Toast.LENGTH_LONG).show();

        // Kembali ke MainActivity dan buka tab Riwayat
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(MainActivity.EXTRA_OPEN_HISTORY, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    // ===================== BACK NAVIGATION =====================

    private boolean isFormDirty() {
        return !etName.getText().toString().trim().isEmpty()
                || !etPhone.getText().toString().trim().isEmpty()
                || !etNotes.getText().toString().trim().isEmpty()
                || quantity != 1
                || pickupDate != null
                || pickupTime != null;
    }

    private void showDiscardDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.discard_title)
                .setMessage(R.string.discard_message)
                .setPositiveButton(R.string.discard_yes, (dialog, which) -> finish())
                .setNegativeButton(R.string.discard_no, null)
                .show();
    }

    /** TextWatcher sederhana untuk menghapus error saat teks berubah. */
    private static class SimpleTextWatcher implements TextWatcher {
        private final EditText editText;

        SimpleTextWatcher(EditText editText) {
            this.editText = editText;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            editText.setError(null);
        }

        @Override
        public void afterTextChanged(Editable s) {
        }
    }
}
