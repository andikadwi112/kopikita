package com.example.kopikita;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.example.kopikita.adapter.MainPagerAdapter;
import com.example.kopikita.util.IntentHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Layar utama aplikasi.
 * - Navigation Drawer, Tabs + ViewPager2, FAB, Options Menu
 * - Log setiap callback lifecycle (lihat di Logcat dengan filter "MainActivity")
 * - Mengatur tombol Back (tutup drawer / dialog konfirmasi keluar)
 */
public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "MainActivity";
    public static final String EXTRA_OPEN_HISTORY = "com.example.kopikita.extra.OPEN_HISTORY";

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Menghubungkan Activity dengan layout XML
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate");

        // Toolbar sebagai App Bar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Navigation Drawer + ikon hamburger
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.nav_open, R.string.nav_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(this);

        // Tabs + ViewPager2 (lateral navigation)
        viewPager = findViewById(R.id.view_pager);
        viewPager.setAdapter(new MainPagerAdapter(this));
        TabLayout tabLayout = findViewById(R.id.tab_layout);
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) ->
                tab.setText(position == MainPagerAdapter.TAB_MENU ? R.string.tab_menu : R.string.tab_history)
        ).attach();
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                navigationView.setCheckedItem(position == MainPagerAdapter.TAB_MENU
                        ? R.id.nav_home : R.id.nav_history);
            }
        });

        // Floating Action Button -> explicit intent ke OrderActivity
        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> startActivity(new Intent(this, OrderActivity.class)));

        // Mengubah perilaku tombol Back (pengganti onBackPressed() yang sudah deprecated)
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (viewPager.getCurrentItem() != MainPagerAdapter.TAB_MENU) {
                    viewPager.setCurrentItem(MainPagerAdapter.TAB_MENU);
                } else {
                    showExitDialog();
                }
            }
        });

        openHistoryIfRequested(getIntent());
    }

    /**
     * Karena launchMode="singleTop", intent baru ke MainActivity yang sudah ada
     * diterima di sini (bukan membuat instance baru).
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        Log.d(TAG, "onNewIntent");
        openHistoryIfRequested(intent);
    }

    private void openHistoryIfRequested(Intent intent) {
        if (intent.getBooleanExtra(EXTRA_OPEN_HISTORY, false)) {
            viewPager.setCurrentItem(MainPagerAdapter.TAB_HISTORY, false);
        }
    }

    // ===================== LIFECYCLE CALLBACKS (Pertemuan 3 - 2.2) =====================

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }

    // ===================== OPTIONS MENU (Pertemuan 5 part 2) =====================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_share) {
            IntentHelper.shareText(this, getString(R.string.share_app_text));
            return true;
        } else if (id == R.id.action_website) {
            IntentHelper.openWebsite(this, getString(R.string.shop_website));
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ===================== NAVIGATION DRAWER =====================

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            viewPager.setCurrentItem(MainPagerAdapter.TAB_MENU);
        } else if (id == R.id.nav_history) {
            viewPager.setCurrentItem(MainPagerAdapter.TAB_HISTORY);
        } else if (id == R.id.nav_order) {
            startActivity(new Intent(this, OrderActivity.class));
        } else if (id == R.id.nav_call) {
            IntentHelper.dialPhone(this, getString(R.string.shop_phone));
        } else if (id == R.id.nav_location) {
            IntentHelper.openMap(this, getString(R.string.shop_address));
        } else if (id == R.id.nav_about) {
            showAboutDialog();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    // ===================== DIALOG =====================

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.nav_about)
                .setIcon(R.drawable.ic_coffee)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.ok, null)
                .setNeutralButton(R.string.action_website, (dialog, which) ->
                        IntentHelper.openWebsite(this, getString(R.string.shop_website)))
                .show();
    }

    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.exit_title)
                .setMessage(R.string.exit_message)
                .setPositiveButton(R.string.exit_yes, (dialog, which) -> finish())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
