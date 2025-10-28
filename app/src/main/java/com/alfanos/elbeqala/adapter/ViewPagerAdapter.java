package com.alfanos.elbeqala.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.alfanos.elbeqala.ui.DashboardFragment;
import com.alfanos.elbeqala.ui.FreeSaleFragment;
import com.alfanos.elbeqala.ui.InventoryFragment;

public class ViewPagerAdapter extends FragmentStateAdapter {

    public ViewPagerAdapter(@NonNull FragmentActivity fa) {
        super(fa);
    }
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new FreeSaleFragment();
            case 1:
                return new DashboardFragment();
            case 2:
                return new InventoryFragment();
            default:
                return new DashboardFragment();

        }

    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
