package com.example.kopikita;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.GestureDetector;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.example.kopikita.data.CoffeeData;
import com.example.kopikita.model.Coffee;
import com.example.kopikita.util.IntentHelper;
import com.example.kopikita.util.PriceCalculator;

/**
 * Detail satu menu kopi.
 * - Menerima EXTRA dari MenuFragment (getIntExtra)
 * - Up button di toolbar (parentActivityName di manifest)
 * - Gesture: ketuk sekali & ketuk dua kali pada gambar
 * - Floating context menu (tekan lama deskripsi)
 * - Popup menu (tombol titik tiga)
 */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_COFFEE_ID = "com.example.kopikita.extra.COFFEE_ID";

    private Coffee coffee;
    private ImageView imgFavorite;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Ambil data yang dikirim lewat intent extra
        int coffeeId = getIntent().getIntExtra(EXTRA_COFFEE_ID, -1);
        coffee = CoffeeData.findById(coffeeId);
        if (coffee == null) {
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(coffee.getName());
            // Tampilkan tombol Up (panah kiri) -> kembali ke parent activity
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        FrameLayout frameImage = findViewById(R.id.frame_image);
        imgFavorite = findViewById(R.id.img_favorite);
        TextView tvName = findViewById(R.id.tv_name);
        TextView tvPrice = findViewById(R.id.tv_price);
        TextView tvDescription = findViewById(R.id.tv_description);
        ImageButton btnMore = findViewById(R.id.btn_more);
        Button btnOrder = findViewById(R.id.btn_order);

        frameImage.setBackgroundColor(ContextCompat.getColor(this, coffee.getColorRes()));
        tvName.setText(coffee.getName());
        tvPrice.setText(PriceCalculator.formatRupiah(coffee.getPrice()));
        tvDescription.setText(coffee.getDescription());
        updateFavoriteIcon();

        // GESTURE DETECTOR: membedakan ketuk sekali dan ketuk dua kali
        GestureDetector gestureDetector = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDown(@NonNull MotionEvent e) {
                        return true;
                    }

                    @Override
                    public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
                        Toast.makeText(DetailActivity.this, R.string.tap_hint, Toast.LENGTH_SHORT).show();
                        return true;
                    }

                    @Override
                    public boolean onDoubleTap(@NonNull MotionEvent e) {
                        toggleFavorite();
                        return true;
                    }
                });
        frameImage.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));

        // FLOATING CONTEXT MENU: daftarkan view yang bisa ditekan lama
        registerForContextMenu(tvDescription);

        // POPUP MENU pada ImageButton
        btnMore.setOnClickListener(this::showPopupMenu);

        // Tombol pesan -> explicit intent ke OrderActivity membawa id kopi
        btnOrder.setOnClickListener(v -> {
            Intent intent = new Intent(this, OrderActivity.class);
            intent.putExtra(OrderActivity.EXTRA_COFFEE_ID, coffee.getId());
            startActivity(intent);
        });
    }

    private void toggleFavorite() {
        coffee.setFavorite(!coffee.isFavorite());
        updateFavoriteIcon();
        int message = coffee.isFavorite() ? R.string.favorite_added : R.string.favorite_removed;
        Toast.makeText(this, getString(message, coffee.getName()), Toast.LENGTH_SHORT).show();
    }

    private void updateFavoriteIcon() {
        imgFavorite.setVisibility(coffee.isFavorite() ? View.VISIBLE : View.INVISIBLE);
    }

    private String getShareText() {
        return getString(R.string.share_coffee_text, coffee.getName(),
                PriceCalculator.formatRupiah(coffee.getPrice()));
    }

    // ===================== FLOATING CONTEXT MENU =====================

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.menu_context_description, menu);
        menu.setHeaderTitle(coffee.getName());
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.ctx_copy) {
            ClipboardManager clipboard = getSystemService(ClipboardManager.class);
            clipboard.setPrimaryClip(ClipData.newPlainText(coffee.getName(), coffee.getDescription()));
            Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
            return true;
        } else if (item.getItemId() == R.id.ctx_share) {
            IntentHelper.shareText(this, getShareText());
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // ===================== POPUP MENU =====================

    private void showPopupMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup_detail, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.popup_share) {
                IntentHelper.shareText(this, getShareText());
                return true;
            } else if (item.getItemId() == R.id.popup_website) {
                IntentHelper.openWebsite(this, getString(R.string.shop_website));
                return true;
            }
            return false;
        });
        popup.show();
    }
}
