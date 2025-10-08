package com.example.pokedex.ui;


import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;


import com.example.pokedex.PokemonEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SharedViewModel extends ViewModel {
    private final ArrayList<PokemonEntry> capturedList = new ArrayList<PokemonEntry>() {};
    private final ArrayList<PokemonEntry> favoriteList = new ArrayList<PokemonEntry>();

    public ArrayList<PokemonEntry> getCapturedList() {
        return capturedList;
    }

    public ArrayList<PokemonEntry> getFavoriteList() {
        return favoriteList;
    }

    public void addCaptured(PokemonEntry pokemon) {

        capturedList.add(pokemon);
        Collections.sort(capturedList, (p1, p2) -> Integer.compare(p1.getId(), p2.getId()));
    }

    public void removeCaptured(PokemonEntry pokemon) {

        capturedList.remove(pokemon);
    }

    public void addFavorite(PokemonEntry pokemon) {
        favoriteList.add(pokemon);
        Collections.sort(favoriteList, (p1, p2) -> Integer.compare(p1.getId(), p2.getId()));
    }

    public void removeFavorite(PokemonEntry pokemon) {
        favoriteList.remove(pokemon);
    }
}
