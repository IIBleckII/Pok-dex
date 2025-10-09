package com.example.pokedex.ui;


import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.recyclerview.widget.RecyclerView;


import com.example.pokedex.AdapterPokemons;
import com.example.pokedex.PokemonEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SharedViewModel extends ViewModel {
    private final ArrayList<PokemonEntry> capturedList = new ArrayList<PokemonEntry>() {};
    private final ArrayList<PokemonEntry> favoriteList = new ArrayList<PokemonEntry>();

    private final AdapterPokemons.OnPokemonActionListener listener=new AdapterPokemons.OnPokemonActionListener() {
        @Override
        public void onCaptured(PokemonEntry pokemon) {
            addCaptured(pokemon);

            getRcvPokemons().getAdapter().notifyDataSetChanged();

            if (getRcvCaptured()!=null){getRcvCaptured().getAdapter().notifyDataSetChanged();}

            if (getRcvFavorites()!=null){getRcvFavorites().getAdapter().notifyDataSetChanged();}
        }

        @Override
        public void onReleased(PokemonEntry pokemon) {
            int index = getCapturedList().indexOf(pokemon);

            removeCaptured(pokemon);
            getRcvPokemons().getAdapter().notifyDataSetChanged();
            if (getRcvCaptured()!=null){getRcvCaptured().getAdapter().notifyItemRemoved(index);}
            if (getRcvFavorites()!=null){getRcvFavorites().getAdapter().notifyDataSetChanged();}
        }

        @Override
        public void onFavorited(PokemonEntry pokemon) {
            addFavorite(pokemon);

            getRcvPokemons().getAdapter().notifyDataSetChanged();
            if (getRcvCaptured()!=null){getRcvCaptured().getAdapter().notifyDataSetChanged();}
            if (getRcvFavorites()!=null){getRcvFavorites().getAdapter().notifyDataSetChanged();}
        }

        @Override
        public void onUnfavorited(PokemonEntry pokemon) {
            int index= getFavoriteList().indexOf(pokemon);

            removeFavorite(pokemon);
            getRcvPokemons().getAdapter().notifyDataSetChanged();
            if (getRcvCaptured()!=null){getRcvCaptured().getAdapter().notifyDataSetChanged();}
            if (getRcvFavorites()!=null){getRcvFavorites().getAdapter().notifyItemRemoved(index);}
        }
    };

    private RecyclerView rcvPokemons;
    private RecyclerView rcvCaptured;
    private RecyclerView rcvFavorites;

    public ArrayList<PokemonEntry> getCapturedList() {
        return capturedList;
    }

    public ArrayList<PokemonEntry> getFavoriteList() {
        return favoriteList;
    }

    public AdapterPokemons.OnPokemonActionListener getListener() {
        return listener;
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

    public RecyclerView getRcvPokemons() {
        return rcvPokemons;
    }

    public void setRcvPokemons(RecyclerView rcvPokemons) {
        this.rcvPokemons = rcvPokemons;
    }

    public RecyclerView getRcvCaptured() {
        return rcvCaptured;
    }

    public void setRcvCaptured(RecyclerView rcvCaptured) {
        this.rcvCaptured = rcvCaptured;
    }

    public RecyclerView getRcvFavorites() {
        return rcvFavorites;
    }

    public void setRcvFavorites(RecyclerView rcvFavorites) {
        this.rcvFavorites = rcvFavorites;
    }
}
