package com.example.kopikita.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.kopikita.fragment.HistoryFragment;
import com.example.kopikita.fragment.MenuFragment;

/**
 * Adapter ViewPager2 untuk tab "Menu" dan "Riwayat" (lateral navigation - tabs & swipe).
 */
public class MainPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_MENU = 0;
    public static final int TAB_HISTORY = 1;

    public MainPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == TAB_HISTORY) {
            return new HistoryFragment();
        }
        return new MenuFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
