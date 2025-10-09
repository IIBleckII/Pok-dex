package com.example.pokedex.ui;

import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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

public class PokemonDetailDialogFragment extends DialogFragment {
    UserDatabaseHelper dbHelper;
    SharedViewModel viewModel;
    private static final String ARG_NAME = "id";

    public static PokemonDetailDialogFragment newInstance(int id) {
        PokemonDetailDialogFragment fragment = new PokemonDetailDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_NAME, id);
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
        Cursor cursor=dbHelper.getPokemon(getArguments().getInt("id"));
        if(cursor!=null && cursor.moveToFirst()){

            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String nome=cursor.getString(cursor.getColumnIndexOrThrow("nome"));
            String tiposStr = cursor.getString(cursor.getColumnIndexOrThrow("tipos"));
            ArrayList<String> tipos= new ArrayList<>();

            if (tiposStr != null && !tiposStr.isEmpty()) {
                tipos = new ArrayList<>(Arrays.asList(tiposStr.split(",")));
            } else {

                tipos = new ArrayList<>();
            }

            int ps=cursor.getInt(cursor.getColumnIndexOrThrow("ps"));
            int ataque=cursor.getInt(cursor.getColumnIndexOrThrow("ataque"));
            int defesa=cursor.getInt(cursor.getColumnIndexOrThrow("defesa"));
            int ataque_especial=cursor.getInt(cursor.getColumnIndexOrThrow("ataque_especial"));
            int defesa_especial=cursor.getInt(cursor.getColumnIndexOrThrow("defesa_especial"));
            int velocidade=cursor.getInt(cursor.getColumnIndexOrThrow("velocidade"));

            String habilidadesStr = cursor.getString(cursor.getColumnIndexOrThrow("habilidades"));
            ArrayList<String> habilidades= new ArrayList<>();
            String habilidade_secreta="";

            habilidades = new ArrayList<>(Arrays.asList(habilidadesStr.split(",")));


            String imgUrl=cursor.getString(cursor.getColumnIndexOrThrow("img_url"));;

            PokemonEntry pokemon=new PokemonEntry(id,nome,tipos,ps,ataque,defesa,ataque_especial,defesa_especial,
                    velocidade,habilidades,habilidade_secreta,imgUrl);


        if (pokemon != null) {
            viewModel=new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
            AdapterPokemons.OnPokemonActionListener listener= viewModel.getListener();

            TextView tvwId=view.findViewById(R.id.tvw_id);
            TextView tvwNome = view.findViewById(R.id.pokemon_name);
            ImageView imgPokemon = view.findViewById(R.id.img_sprite);
            ImageButton btnCaptured=view.findViewById(R.id.btn_captured);
            ImageButton btnFavorite=view.findViewById(R.id.btn_favorite);

            TextView tvwAbility1 = view.findViewById(R.id.tvwAbility1);
            TextView tvwAbility2 = view.findViewById(R.id.tvwAbility2);
            ProgressBar hpBar = view.findViewById(R.id.hp_bar);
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


            tvwAbility1.setText(pokemon.getHabilidades().get(0).substring(0, 1).toUpperCase() +
                    pokemon.getHabilidades().get(0).substring(1).toLowerCase());
            tvwAbility2.setText(pokemon.getHabilidades().get(1).substring(0, 1).toUpperCase() +
                    pokemon.getHabilidades().get(1).substring(1).toLowerCase());


            hpBar.setProgress(pokemon.getPs());
            atkBar.setProgress(pokemon.getAtaque());
            defBar.setProgress(pokemon.getDefesa());
            spaBar.setProgress(pokemon.getAtaque_especial());
            spdBar.setProgress(pokemon.getDefesa_especial());
            velBar.setProgress(pokemon.getVelocidade());
        }
        }
    }
}
