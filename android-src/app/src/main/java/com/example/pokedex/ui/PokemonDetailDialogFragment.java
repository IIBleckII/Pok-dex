package com.example.pokedex.ui;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.pokedex.AdapterPokemons;
import com.example.pokedex.MainActivity;
import com.example.pokedex.PokemonEntry;
import com.example.pokedex.R;
import com.example.pokedex.UserDatabaseHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

public class PokemonDetailDialogFragment extends DialogFragment {
    UserDatabaseHelper dbHelper;
    SharedViewModel viewModel;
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
    Map<String, String> darkenedColors = Map.ofEntries(
            Map.entry("normal", "#7F7A56"),
            Map.entry("fire", "#B64A1F"),
            Map.entry("water", "#4E74B1"),
            Map.entry("electric", "#C49F1E"),
            Map.entry("grass", "#5C8C3E"),
            Map.entry("ice", "#6B9992"),
            Map.entry("fighting", "#9E2323"),
            Map.entry("poison", "#862C7F"),
            Map.entry("ground", "#B38B52"),
            Map.entry("flying", "#7F76D1"),
            Map.entry("psychic", "#D05C73"),
            Map.entry("bug", "#8A9A14"),
            Map.entry("rock", "#8D6F2D"),
            Map.entry("ghost", "#5D4774"),
            Map.entry("dragon", "#4F2BCF"),
            Map.entry("dark", "#5A4739"),
            Map.entry("steel", "#8F8F9F"),
            Map.entry("fairy", "#A14E88")
    );
    private static final String ARG_POKEMON = "pokemon";

    public static PokemonDetailDialogFragment newInstance(PokemonEntry pokemon) {
        PokemonDetailDialogFragment fragment = new PokemonDetailDialogFragment();
        Bundle args = new Bundle();
        args.putParcelable(ARG_POKEMON, pokemon);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_pokemon_detail, container, false);
    }
    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {

            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper=new UserDatabaseHelper(getContext());
        PokemonEntry pokemon = getArguments().getParcelable(ARG_POKEMON);


        if (pokemon != null) {
            viewModel=new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
            AdapterPokemons.OnPokemonActionListener listener= viewModel.getListener();


            TextView tvwId=view.findViewById(R.id.tvw_id);
            TextView tvwNome = view.findViewById(R.id.pokemon_name);
            ImageView imgPokemon = view.findViewById(R.id.img_sprite);
            ImageButton btnCaptured=view.findViewById(R.id.btn_captured);
            ImageButton btnFavorite=view.findViewById(R.id.btn_favorite);
            TextView tvwFirstType=view.findViewById(R.id.tvw_first_type);
            TextView tvwSecondType=view.findViewById(R.id.tvw_second_type);
            LinearLayout linearLayout=view.findViewById(R.id.items);
            ConstraintLayout constraintLayout=view.findViewById(R.id.constraint_layout);

            TextView tvwAbility1 = view.findViewById(R.id.tvwAbility1);
            TextView tvwAbility2 = view.findViewById(R.id.tvwAbility2);
            TextView tvwHiddenAbility= view.findViewById(R.id.tvwHiddenAbility);
            TextView tvwHiddenAbilityTitle= view.findViewById(R.id.tvwHiddenAbilityTitle);
            ProgressBar hpBar = view.findViewById(R.id.hp_bar);
            TextView hpNumber= view.findViewById(R.id.hp_number);
            TextView atkNumber= view.findViewById(R.id.atk_number);
            TextView defNumber= view.findViewById(R.id.def_number);
            TextView spaNumber= view.findViewById(R.id.spa_number);
            TextView spdNumber= view.findViewById(R.id.spd_number);
            TextView velNumber= view.findViewById(R.id.vel_number);
            ProgressBar atkBar = view.findViewById(R.id.atk_bar);
            ProgressBar defBar = view.findViewById(R.id.def_bar);
            ProgressBar spaBar = view.findViewById(R.id.spa_bar);
            ProgressBar spdBar = view.findViewById(R.id.spd_bar);
            ProgressBar velBar = view.findViewById(R.id.vel_bar);




            String name=((MainActivity) getContext()).getName();

            tvwNome.setText(pokemon.getNome().substring(0, 1).toUpperCase() + pokemon.getNome().substring(1).toLowerCase());
            Glide.with(this).load(pokemon.getImgUrl()).into(imgPokemon);
            tvwId.setText("#" + String.valueOf(pokemon.getId()));

            boolean is_captured = dbHelper.isCapturedRegistered(name, pokemon.getId());
            if(!is_captured) {
                btnCaptured.setImageResource(R.drawable.not_captured_icon);
            } else {
                btnCaptured.setImageResource(R.drawable.captured_icon);
            }
            btnCaptured.setScaleType(ImageView.ScaleType.FIT_CENTER);
            btnCaptured.setOnClickListener(v -> {
                boolean captured=dbHelper.isCapturedRegistered(name, pokemon.getId());;
                if (captured) {
                    dbHelper.deleteCaptured(name, pokemon.getId());
                    btnCaptured.setImageResource(R.drawable.not_captured_icon);
                    listener.onReleased(pokemon);

                } else {
                    dbHelper.registerCaptured(name, pokemon.getId());
                    btnCaptured.setImageResource(R.drawable.captured_icon);
                    listener.onCaptured(pokemon);
                }
                btnCaptured.setScaleType(ImageView.ScaleType.FIT_CENTER);
            });

            boolean is_favorite = dbHelper.isFavoriteRegistered(name, pokemon.getId());
            if(!is_favorite) {
                btnFavorite.setImageResource(R.drawable.not_favorite_icon);
            } else {
                btnFavorite.setImageResource(R.drawable.favorite_icon);
            }
            btnFavorite.setScaleType(ImageView.ScaleType.FIT_CENTER);
            btnFavorite.setOnClickListener(v -> {
                boolean favorite=dbHelper.isFavoriteRegistered(name, pokemon.getId());;
                if (favorite) {
                    dbHelper.deleteFavorite(name, pokemon.getId());
                    btnFavorite.setImageResource(R.drawable.not_favorite_icon);
                    listener.onUnfavorited(pokemon);

                } else {
                    dbHelper.registerFavorite(name, pokemon.getId());
                    btnFavorite.setImageResource(R.drawable.favorite_icon);
                    listener.onFavorited(pokemon);
                }
                btnFavorite.setScaleType(ImageView.ScaleType.FIT_CENTER);
            });

            Glide.with(this).load(pokemon.getImgUrl()).into(imgPokemon);

            tvwFirstType.setText(pokemon.getTipos().get(0).toUpperCase());
            if(pokemon.getTipos().size() > 1){
                tvwSecondType.setText(pokemon.getTipos().get(1).toUpperCase());
            }
            else{
                tvwSecondType.setVisibility(View.GONE);
            }
            tvwAbility1.setText(pokemon.getHabilidades().get(0).substring(0, 1).toUpperCase() +
                    pokemon.getHabilidades().get(0).substring(1).toLowerCase());
            if(pokemon.getHabilidades().size()>1){
                tvwAbility2.setText(pokemon.getHabilidades().get(1).substring(0, 1).toUpperCase() +
                        pokemon.getHabilidades().get(1).substring(1).toLowerCase());
            }else {
                tvwAbility2.setVisibility(View.GONE);
            }
            System.out.println(pokemon.getHabilidade_secreta());
            if(pokemon.getHabilidade_secreta()!=""){
                tvwHiddenAbility.setText("Habilidade Secreta: "+
                        pokemon.getHabilidade_secreta().substring(0, 1).toUpperCase() +
                        pokemon.getHabilidade_secreta().substring(1).toLowerCase());
            }else {
                tvwHiddenAbility.setVisibility(View.GONE);
                tvwHiddenAbilityTitle.setVisibility(View.GONE);
            }
            int pokemonColor =Color.parseColor(colors.get(pokemon.getTipos().get(0)));
            int pokemonDarkColor =Color.parseColor(darkenedColors.get(pokemon.getTipos().get(0)));
            linearLayout.setBackgroundColor(pokemonColor);
            constraintLayout.setBackgroundColor(pokemonColor);
            int[] points = {pokemon.getPs(),
                    pokemon.getAtaque(),pokemon.getDefesa(),
                    pokemon.getAtaque_especial(),pokemon.getDefesa_especial(),
                    pokemon.getVelocidade()};
            int maxPoints = points[0];

            for (int i = 1; i < points.length; i++) {
                if (points[i] > maxPoints) {
                    maxPoints = points[i];
                }
            }
            hpBar.setMax(maxPoints);
            atkBar.setMax(maxPoints);
            defBar.setMax(maxPoints);
            spaBar.setMax(maxPoints);
            spdBar.setMax(maxPoints);
            velBar.setMax(maxPoints);

            hpBar.getProgressDrawable().setColorFilter(pokemonDarkColor, android.graphics.PorterDuff.Mode.SRC_IN);
            atkBar.getProgressDrawable().setColorFilter(pokemonDarkColor, android.graphics.PorterDuff.Mode.SRC_IN);
            defBar.getProgressDrawable().setColorFilter(pokemonDarkColor, android.graphics.PorterDuff.Mode.SRC_IN);
            spaBar.getProgressDrawable().setColorFilter(pokemonDarkColor, android.graphics.PorterDuff.Mode.SRC_IN);
            spdBar.getProgressDrawable().setColorFilter(pokemonDarkColor, android.graphics.PorterDuff.Mode.SRC_IN);
            velBar.getProgressDrawable().setColorFilter(pokemonDarkColor, android.graphics.PorterDuff.Mode.SRC_IN);

            hpNumber.setText(String.valueOf(pokemon.getPs()));
            atkNumber.setText(String.valueOf(pokemon.getAtaque()));
            defNumber.setText(String.valueOf(pokemon.getDefesa()));
            spaNumber.setText(String.valueOf(pokemon.getAtaque_especial()));
            spdNumber.setText(String.valueOf(pokemon.getDefesa_especial()));
            velNumber.setText(String.valueOf(pokemon.getVelocidade()));
            hpBar.setProgress(pokemon.getPs());
            atkBar.setProgress(pokemon.getAtaque());
            defBar.setProgress(pokemon.getDefesa());
            spaBar.setProgress(pokemon.getAtaque_especial());
            spdBar.setProgress(pokemon.getDefesa_especial());
            velBar.setProgress(pokemon.getVelocidade());
        }
        }
    }

