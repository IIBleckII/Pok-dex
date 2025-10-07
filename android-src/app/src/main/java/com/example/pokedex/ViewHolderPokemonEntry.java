package com.example.pokedex;

import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class ViewHolderPokemonEntry extends
        RecyclerView.ViewHolder{
    TextView tvwNome;
    TextView tvwId;
    ImageView imgSprite;
    ImageButton btnCaptured;
    ImageButton btnFavorite;
    public ViewHolderPokemonEntry(View itemView) {
        super(itemView);
        imgSprite = itemView.findViewById(R.id.img_sprite);
        tvwNome = itemView.findViewById(R.id.pokemon_name);
        tvwId = itemView.findViewById(R.id.tvw_id);
        btnCaptured=itemView.findViewById(R.id.btn_captured);
        btnFavorite=itemView.findViewById(R.id.btn_favorite);
    }
}