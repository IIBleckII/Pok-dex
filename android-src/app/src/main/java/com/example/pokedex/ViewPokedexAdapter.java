package com.example.pokedex;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.pokedex.ui.CapturedFragment;
import com.example.pokedex.ui.FavoritesFragment;
import com.example.pokedex.ui.PokedexFragment;

public class ViewPokedexAdapter extends FragmentStateAdapter {

    public ViewPokedexAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new PokedexFragment();
            case 1:
                return new FavoritesFragment();
            case 2:
                return new CapturedFragment();
            default:
                return new PokedexFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
