package com.example.pokedex;

import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

public class ViewHolderPokemonEntry extends
        RecyclerView.ViewHolder{
    ConstraintLayout constraintLayout;
    LinearLayout linearLayout;
    TextView tvwNome;
    TextView tvwId;
    TextView tvwFirstType;
    TextView tvwSecondType;
    ImageView imgSprite;
    ImageButton btnCaptured;
    ImageButton btnFavorite;
    public ViewHolderPokemonEntry(View itemView) {
        super(itemView);
        constraintLayout = itemView.findViewById(R.id.constraint_layout);
        linearLayout = itemView.findViewById(R.id.linearLayout);
        imgSprite = itemView.findViewById(R.id.img_sprite);
        tvwNome = itemView.findViewById(R.id.pokemon_name);
        tvwId = itemView.findViewById(R.id.tvw_id);
        tvwFirstType = itemView.findViewById(R.id.tvw_first_type);
        tvwSecondType = itemView.findViewById(R.id.tvw_second_type);
        btnCaptured=itemView.findViewById(R.id.btn_captured);
        btnFavorite=itemView.findViewById(R.id.btn_favorite);
    }
}