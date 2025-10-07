package com.example.pokedex;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class AdapterPokemons extends
        RecyclerView.Adapter {
    Context context;
    UserDatabaseHelper dbhelper;
    ArrayList<PokemonEntry> arrayPokemons;

    public AdapterPokemons(ArrayList<PokemonEntry> arrayPokemons, Context context,UserDatabaseHelper dbhelper) {
        this.arrayPokemons = arrayPokemons;
        this.context=context;
        this.dbhelper=dbhelper;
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

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        PokemonEntry pokemon =arrayPokemons.get(position);
        String name =((MainActivity) context).getName();
        ViewHolderPokemonEntry viewHolder=((ViewHolderPokemonEntry)holder);
        viewHolder.tvwNome.setText(pokemon.getNome().substring(0, 1).toUpperCase() + pokemon.getNome().substring(1).toLowerCase());
        Glide.with(context).load(pokemon.getImgUrl()).into(viewHolder.imgSprite);
        viewHolder.tvwId.setText("#" + String.valueOf(pokemon.getId()));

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

            } else {
                dbhelper.registerCaptured(name, pokemon.getId());
                viewHolder.btnCaptured.setImageResource(R.drawable.captured_icon);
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
            boolean favorite=dbhelper.isFavoriteRegistered(name, pokemon.getId());;
            if (favorite) {
                dbhelper.deleteFavorite(name, pokemon.getId());
                viewHolder.btnFavorite.setImageResource(R.drawable.not_favorite_icon);

            } else {
                dbhelper.registerFavorite(name, pokemon.getId());
                viewHolder.btnFavorite.setImageResource(R.drawable.favorite_icon);
            }
            viewHolder.btnFavorite.setScaleType(ImageView.ScaleType.FIT_CENTER);
        });
    }

    @Override
    public int getItemCount() {
        return arrayPokemons.size();
    }
}