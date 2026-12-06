package com.andreafilice.lavorami.wrapped;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.andreafilice.lavorami.R;

public class StoriesPagerAdapter extends FragmentStateAdapter {
    private final int totalStories;
    private final int[] id_storie = {R.raw.wrap_01, R.raw.wrap_02, R.raw.wrap_03, R.raw.wrap_04, R.raw.wrap_05, R.raw.wrap_06, R.raw.wrap_07, R.raw.wrap_08};

    public StoriesPagerAdapter(@NonNull FragmentActivity activity, int totalStories) {
        super(activity);
        this.totalStories = totalStories;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return StoryFragment.newInstance(id_storie[position], position == totalStories - 1);
    }

    @Override
    public int getItemCount() {
        return totalStories;
    }

}