package com.example.pokedex.ui;

import android.animation.ObjectAnimator;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;


import com.example.pokedex.AdapterPokemons;

import com.example.pokedex.PokemonEntry;
import com.example.pokedex.R;
import com.example.pokedex.UserDatabaseHelper;
import com.google.android.material.tabs.TabLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class PokedexFragment extends Fragment {
    ArrayList<PokemonEntry> arrayPokemons;
    RecyclerView rcvPokemons;
    SharedViewModel viewModel;
    AdapterPokemons adapterPokemons;
    Map<String, int[]> pokemonGenerations = Map.ofEntries(
            Map.entry("Gen 1", new int[]{1, 151}),
            Map.entry("Gen 2", new int[]{152, 251}),
            Map.entry("Gen 3", new int[]{252, 386}),
            Map.entry("Gen 4", new int[]{387, 493}),
            Map.entry("Gen 5", new int[]{494, 649}),
            Map.entry("Gen 6", new int[]{650, 721}),
            Map.entry("Gen 7", new int[]{722, 809}),
            Map.entry("Gen 8", new int[]{810, 905}),
            Map.entry("Gen 9", new int[]{906, 1025})
    );
    Map<String, String> pokemonTypes = Map.ofEntries(
            Map.entry("Normal", "normal"),
            Map.entry("Fogo", "fire"),
            Map.entry("Água", "water"),
            Map.entry("Planta", "grass"),
            Map.entry("Elétrico", "electric"),
            Map.entry("Gelo", "ice"),
            Map.entry("Lutador", "fighting"),
            Map.entry("Venenoso", "poison"),
            Map.entry("Terrestre", "ground"),
            Map.entry("Voador", "flying"),
            Map.entry("Psíquico", "psychic"),
            Map.entry("Inseto", "bug"),
            Map.entry("Pedra", "rock"),
            Map.entry("Fantasma", "ghost"),
            Map.entry("Dragão", "dragon"),
            Map.entry("Sombrio", "dark"),
            Map.entry("Aço", "steel"),
            Map.entry("Fada", "fairy")
    );
    private RelativeLayout loadingOverlay;
    private ImageView loadingPokeball;
    ViewPager2 viewPager;
    TabLayout tabLayout;
    Button btnTypes;
    private String selectedGen = "Todas";
    private String selectedType = "Todos";
    Button btnGen;
    TextView loadPercent;

    UserDatabaseHelper dbHelper;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pokedex, container, false);


        dbHelper = new UserDatabaseHelper(getContext());
         btnGen = view.findViewById(R.id.btnGen);
         btnTypes = view.findViewById(R.id.btnTypes);
        viewModel =new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        rcvPokemons = view.findViewById(R.id.rcv_pokemon);
        rcvPokemons.setVisibility(View.INVISIBLE);
        viewModel.setRcvPokemons(rcvPokemons);

        loadingOverlay = view.findViewById(R.id.loadingView);
        loadPercent = view.findViewById(R.id.tvw_percent);
        loadingPokeball = view.findViewById(R.id.loadingPokeball);
        ObjectAnimator rotation = ObjectAnimator.ofFloat(loadingPokeball, "rotation", 0f, 360f);
        rotation.setDuration(1500);
        rotation.setRepeatCount(ObjectAnimator.INFINITE);
        rotation.setInterpolator(new LinearInterpolator());

        rotation.start();
         viewPager= requireActivity().findViewById(R.id.viewPager);
         tabLayout= requireActivity().findViewById(R.id.tabLayout);


        btnGen.setOnClickListener(v -> {
            List<String> gens = Arrays.asList(
                    "Todas", "Gen 1", "Gen 2", "Gen 3", "Gen 4",
                    "Gen 5", "Gen 6", "Gen 7", "Gen 8", "Gen 9"
            );

            new FilterBottomSheet("Selecione a Geração", gens, selected -> {
                selectedGen = selected;
                btnGen.setText(selected);
                applyFilters();
            }).show(getParentFragmentManager(), "genSheet");
        });

        btnTypes.setOnClickListener(v -> {
            List<String> types = Arrays.asList(
                    "Todos", "Normal", "Fogo", "Água", "Planta", "Elétrico", "Gelo",
                    "Lutador", "Venenoso", "Terrestre", "Voador", "Psíquico", "Inseto",
                    "Pedra", "Fantasma", "Dragão", "Sombrio", "Aço", "Fada"
            );

            new FilterBottomSheet("Selecione o Tipo", types, selected -> {
                selectedType = selected;
                btnTypes.setText(selected);
                applyFilters();
            }).show(getParentFragmentManager(), "typeSheet");

        });

        btnTypes.setClickable(false);
        btnGen.setClickable(false);





        atualizaRV();
        AddPokemon(1, 1025, 50);


        return view;
    }

    private void applyFilters() {
        String gen =selectedGen;
        String type =selectedType;
        List<PokemonEntry> filtered = new ArrayList<>();

        if(adapterPokemons.getAllPokemons()==null) return;
        for (PokemonEntry p : adapterPokemons.getAllPokemons()) {
            if (!gen.equals("Todas") && (p.getId() < pokemonGenerations.get(gen)[0] || p.getId() >  pokemonGenerations.get(gen)[1])) continue;
            if (!type.equals("Todos") && !p.getTipos().contains(pokemonTypes.get(type))) continue;

            filtered.add(p);
        }
        adapterPokemons.UpdateList(filtered);
    }



    public void getPokemon(Cursor cursor){

        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        String nome=cursor.getString(cursor.getColumnIndexOrThrow("nome"));
        String tiposStr = cursor.getString(cursor.getColumnIndexOrThrow("tipos"));
        ArrayList<String> tipos= new ArrayList<>();

        if (tiposStr != null && !tiposStr.isEmpty()) {
            tipos = new ArrayList<>(Arrays.asList(tiposStr.split(",")));
        } else {

            tipos = new ArrayList<>();
        }
        String habilidade_secreta=cursor.getString(cursor.getColumnIndexOrThrow("habilidade_secreta"));;
        int ps=cursor.getInt(cursor.getColumnIndexOrThrow("ps"));
        int ataque=cursor.getInt(cursor.getColumnIndexOrThrow("ataque"));
        int defesa=cursor.getInt(cursor.getColumnIndexOrThrow("defesa"));
        int ataque_especial=cursor.getInt(cursor.getColumnIndexOrThrow("ataque_especial"));
        int defesa_especial=cursor.getInt(cursor.getColumnIndexOrThrow("defesa_especial"));
        int velocidade=cursor.getInt(cursor.getColumnIndexOrThrow("velocidade"));

        String habilidadesStr = cursor.getString(cursor.getColumnIndexOrThrow("habilidades"));
        ArrayList<String> habilidades= new ArrayList<>();
        if (habilidadesStr!=null) habilidades = new ArrayList<>(Arrays.asList(habilidadesStr.split(",")));


        String imgUrl=cursor.getString(cursor.getColumnIndexOrThrow("img_url"));;

        PokemonEntry pokemon=new PokemonEntry(id,nome,tipos,ps,ataque,defesa,ataque_especial,defesa_especial,
                velocidade,habilidades,habilidade_secreta,imgUrl);

        arrayPokemons.add(pokemon);
        Collections.sort(arrayPokemons, (p1, p2) -> Integer.compare(p1.getId(), p2.getId()));
    }

    public JSONObject httpRequest(int intId){
        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + intId);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            int statusCode = connection.getResponseCode();
            System.out.println("Código de Status: " + statusCode);

            if(statusCode == HttpURLConnection.HTTP_OK){
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String strLine;
                StringBuilder response = new StringBuilder();
                while ((strLine = reader.readLine()) != null){
                    response.append(strLine);
                }
                reader.close();

                JSONObject jsonObject = new JSONObject(response.toString());
                return jsonObject;
            }
            else {
                System.out.println("Falha na requisição. Código de erro: " + statusCode);
            }
            connection.disconnect();
        } catch (Exception e){
            System.out.println(e);
        }
        return null;
    }

    private void atualizaRV() {
        arrayPokemons = new ArrayList<PokemonEntry>();

        adapterPokemons=new AdapterPokemons(arrayPokemons,getContext(),
                dbHelper,viewModel.getListener(),requireActivity().getSupportFragmentManager());
        rcvPokemons.setAdapter(adapterPokemons);
        RecyclerView.LayoutManager manager =
                new LinearLayoutManager(getContext(),
                        LinearLayoutManager.VERTICAL,
                        false);
        rcvPokemons.setLayoutManager(manager);


    }

    public PokemonEntry getPokemonEntryFromJson(JSONObject response) {
        try {
            ArrayList<String> pokemonTipos = new ArrayList();
            ArrayList<String> pokemonHabilidades = new ArrayList();
            String pokemonHiddenAbility="";

            JSONArray tipos = response.getJSONArray("types");
            JSONArray stats = response.getJSONArray("stats");
            JSONArray abilities = response.getJSONArray("abilities");

            for (int i = 0; i < tipos.length(); i++) {
                pokemonTipos.add((String) ((JSONObject) tipos.getJSONObject(i).get("type")).get("name"));
            }
            Boolean is_hidden;
            for (int i = 0; i < abilities.length(); i++) {
                is_hidden=((Boolean) abilities.getJSONObject(i).get("is_hidden"));
                if(is_hidden){
                    pokemonHiddenAbility=((String) ((JSONObject) abilities.getJSONObject(i).get("ability")).get("name"));
                }else {
                    pokemonHabilidades.add((String) ((JSONObject) abilities.getJSONObject(i).get("ability")).get("name"));
                }
            }
            PokemonEntry pokemon=new PokemonEntry(
                    response.getInt("id"),
                    response.getString("name"),
                    pokemonTipos,
                    stats.getJSONObject(0).getInt("base_stat"),
                    stats.getJSONObject(1).getInt("base_stat"),
                    stats.getJSONObject(2).getInt("base_stat"),
                    stats.getJSONObject(3).getInt("base_stat"),
                    stats.getJSONObject(4).getInt("base_stat"),
                    stats.getJSONObject(5).getInt("base_stat"),
                    pokemonHabilidades,
                    pokemonHiddenAbility,
                    response.getJSONObject("sprites").getString("front_default"));
            dbHelper.registerPokemon(String.valueOf(pokemon.getId()),
                    pokemon.getNome(),
                    pokemon.getTipos(),
                    String.valueOf(pokemon.getPs()),
                    String.valueOf(pokemon.getAtaque()),
                    String.valueOf(pokemon.getAtaque_especial()),
                    String.valueOf(pokemon.getDefesa()),
                    String.valueOf(pokemon.getDefesa_especial()),
                    String.valueOf(pokemon.getVelocidade()),
                    pokemon.getHabilidades(),
                    pokemon.getHabilidade_secreta(),
                    pokemon.getImgUrl());
            return pokemon;
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }
    private void AddPokemon(int start, int end, int batchSize) {

        ArrayList<Integer> ids = new ArrayList<>();
        for (int i = start; i <= end; i++) ids.add(i);

        ArrayList<ArrayList<Integer>> batches = new ArrayList<>();

        for (int i = 0; i < ids.size(); i += batchSize) {
            batches.add(new ArrayList<>(ids.subList(i, Math.min(i + batchSize, ids.size()))));
        }

        processBatch(batches, 0);
    }

    private void processBatch(ArrayList<ArrayList<Integer>> batches, int index) {

        if (index >= batches.size()) {
            requireActivity().runOnUiThread(() -> {
                loadingOverlay.setVisibility(View.GONE);
                rcvPokemons.setVisibility(View.VISIBLE);
                adapterPokemons.setAllPokemons(arrayPokemons);
                rcvPokemons.getAdapter().notifyDataSetChanged();
                viewPager.setUserInputEnabled(true);
                tabLayout.setEnabled(true);
                btnTypes.setClickable(true);
                btnGen.setClickable(true);


                for (int i = 0; i < tabLayout.getTabCount(); i++) {
                    View tab = ((ViewGroup) tabLayout.getChildAt(0)).getChildAt(i);
                    tab.setClickable(true);
                }
            });
            return;
        }
        requireActivity().runOnUiThread(() -> {
            loadPercent.setText(String.valueOf(Math.round(index * 100.0) / batches.size()) + "%");
        });
        ArrayList<Integer> currentBatch = batches.get(index);

        downloadBatch(currentBatch, () -> {
            processBatch(batches, index + 1);
        });
    }
    private void downloadBatch(ArrayList<Integer> batch, Runnable onFinish) {

        AtomicInteger counter =
                new AtomicInteger(0);

        for (int id : batch) {

            Cursor cursor = dbHelper.getPokemon(id);

            if (cursor != null && cursor.moveToFirst()) {

                getPokemon(cursor);
                cursor.close();

                if (counter.incrementAndGet() == batch.size()) onFinish.run();

                continue;
            }

            if (cursor != null) cursor.close();

            new Thread(() -> {
                JSONObject json = httpRequest(id);

                if (json != null) {
                    PokemonEntry p = getPokemonEntryFromJson(json);

                    requireActivity().runOnUiThread(() -> {
                        arrayPokemons.add(p);
                        Collections.sort(arrayPokemons, (p1, p2) -> Integer.compare(p1.getId(), p2.getId()));
                    });
                }

                if (counter.incrementAndGet() == batch.size()) onFinish.run();

            }).start();
        }
    }





}

