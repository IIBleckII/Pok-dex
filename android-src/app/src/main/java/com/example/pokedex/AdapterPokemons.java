package com.example.pokedex;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.fragment.app.FragmentManager;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pokedex.ui.PokemonDetailDialogFragment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Dictionary;
import java.util.List;
import java.util.Map;

public class AdapterPokemons extends
        RecyclerView.Adapter {
    public interface OnPokemonActionListener {
        void onCaptured(PokemonEntry pokemon);
        void onReleased(PokemonEntry pokemon);
        void onFavorited(PokemonEntry pokemon);
        void onUnfavorited(PokemonEntry pokemon);
    }
    Context context;
    UserDatabaseHelper dbhelper;
    ArrayList<PokemonEntry> arrayPokemons;
    ArrayList<PokemonEntry> allPokemons;
    OnPokemonActionListener listener;
    FragmentManager fragmentManager;
    Map<String, String> colors = Map.ofEntries(
            Map.entry("normal", "#A8A77A"),
            Map.entry("fire", "#EE8130"),
            Map.entry("water", "#6390F0"),
            Map.entry("electric", "#F7D02C"),
            Map.entry("grass", "#7AC74C"),
            Map.entry("ice", "#96D9D6"),
            Map.entry("fighting", "#C22E28"),
            Map.entry("poison", "#A33EA1"),
            Map.entry("ground", "#E2BF65"),
            Map.entry("flying", "#A98FF3"),
            Map.entry("psychic", "#F95587"),
            Map.entry("bug", "#A6B91A"),
            Map.entry("rock", "#B6A136"),
            Map.entry("ghost", "#735797"),
            Map.entry("dragon", "#6F35FC"),
            Map.entry("dark", "#705746"),
            Map.entry("steel", "#B7B7CE"),
            Map.entry("fairy", "#D685AD")
    );

    public AdapterPokemons(ArrayList<PokemonEntry> arrayPokemons,
                           Context context,UserDatabaseHelper dbhelper,
                           OnPokemonActionListener listener,FragmentManager fragmentManager) {
        this.arrayPokemons = arrayPokemons;
        this.context=context;
        this.dbhelper=dbhelper;
        this.listener=listener;
        this.fragmentManager=fragmentManager;

    }



    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(
                parent.getContext()).inflate(
                R.layout.pokemon_entry,
                parent,
                false);
        ViewHolderPokemonEntry viewHolderPokemonEntry =
                new ViewHolderPokemonEntry(view);
        return viewHolderPokemonEntry;
    }

    public void setAllPokemons(ArrayList<PokemonEntry> allPokemons) {
        this.allPokemons = new ArrayList<>(allPokemons);
    }

    public void UpdateList(List<PokemonEntry> newArray) {
        arrayPokemons.clear();
        arrayPokemons.addAll(newArray);
        notifyDataSetChanged();
    }

    public ArrayList<PokemonEntry> getAllPokemons() {
        return allPokemons;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {

        PokemonEntry pokemon =arrayPokemons.get(position);
        String name =((MainActivity) context).getName();
        ViewHolderPokemonEntry viewHolder=((ViewHolderPokemonEntry)holder);
        viewHolder.tvwNome.setText(pokemon.getNome().substring(0, 1).toUpperCase() + pokemon.getNome().substring(1).toLowerCase());
        Glide.with(context).load(pokemon.getImgUrl()).into(viewHolder.imgSprite);
        viewHolder.tvwId.setText("#" + String.valueOf(pokemon.getId()));



        viewHolder.tvwFirstType.setText(pokemon.getTipos().get(0).toUpperCase());



        if(pokemon.getTipos().size() > 1){
            viewHolder.tvwSecondType.setText(pokemon.getTipos().get(1).toUpperCase());
            viewHolder.tvwSecondType.setVisibility(View.VISIBLE);

        }
        else{
            viewHolder.tvwSecondType.setVisibility(View.GONE);

        }

        viewHolder.constraintLayout.setBackgroundColor(Color.parseColor(colors.get(pokemon.getTipos().get(0))));

        boolean is_captured = dbhelper.isCapturedRegistered(name, pokemon.getId());
        if(!is_captured) {
            viewHolder.btnCaptured.setImageResource(R.drawable.not_captured_icon);
        } else {
            viewHolder.btnCaptured.setImageResource(R.drawable.captured_icon);
        }
        viewHolder.btnCaptured.setScaleType(ImageView.ScaleType.FIT_CENTER);
        viewHolder.btnCaptured.setOnClickListener(v -> {
            boolean captured=dbhelper.isCapturedRegistered(name, pokemon.getId());;
            if (captured) {
                dbhelper.deleteCaptured(name, pokemon.getId());
                viewHolder.btnCaptured.setImageResource(R.drawable.not_captured_icon);
                listener.onReleased(pokemon);

            } else {
                dbhelper.registerCaptured(name, pokemon.getId());
                viewHolder.btnCaptured.setImageResource(R.drawable.captured_icon);
                listener.onCaptured(pokemon);
            }
            viewHolder.btnCaptured.setScaleType(ImageView.ScaleType.FIT_CENTER);
        });

        boolean is_favorite = dbhelper.isFavoriteRegistered(name, pokemon.getId());
        if(!is_favorite) {
            viewHolder.btnFavorite.setImageResource(R.drawable.not_favorite_icon);
        } else {
            viewHolder.btnFavorite.setImageResource(R.drawable.favorite_icon);
        }
        viewHolder.btnFavorite.setScaleType(ImageView.ScaleType.FIT_CENTER);
        viewHolder.btnFavorite.setOnClickListener(v -> {
            boolean favorite=dbhelper.isFavoriteRegistered(name, pokemon.getId());
            System.out.println(favorite);
            if (favorite) {
                dbhelper.deleteFavorite(name, pokemon.getId());
                viewHolder.btnFavorite.setImageResource(R.drawable.not_favorite_icon);
                listener.onUnfavorited(pokemon);

            } else {
                dbhelper.registerFavorite(name, pokemon.getId());
                viewHolder.btnFavorite.setImageResource(R.drawable.favorite_icon);
                listener.onFavorited(pokemon);
            }
            viewHolder.btnFavorite.setScaleType(ImageView.ScaleType.FIT_CENTER);
        });

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PokemonDetailDialogFragment pokemonDetailDialogFragment=PokemonDetailDialogFragment.newInstance(pokemon);
                pokemonDetailDialogFragment.show(fragmentManager,"Details");
            }
        });
    }

    @Override
    public int getItemCount() {
        return arrayPokemons.size();
    }
}