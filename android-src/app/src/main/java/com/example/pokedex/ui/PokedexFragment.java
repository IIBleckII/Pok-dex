package com.example.pokedex.ui;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pokedex.AdapterPokemons;
import com.example.pokedex.MainActivity;
import com.example.pokedex.PokemonEntry;
import com.example.pokedex.R;
import com.example.pokedex.UserDatabaseHelper;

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

public class PokedexFragment extends Fragment {
    ArrayList<PokemonEntry> arrayPokemons;
    RecyclerView rcvPokemons;
    SharedViewModel viewModel;
    UserDatabaseHelper dbHelper;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pokedex, container, false);


        dbHelper = new UserDatabaseHelper(getContext());

        viewModel =new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        rcvPokemons = view.findViewById(R.id.rcv_pokemon);
        viewModel.setRcvPokemons(rcvPokemons);

        atualizaRV();
        for(int i=1;i<50;i++)
        {
            Cursor cursor=dbHelper.getPokemon(i);
            if(cursor!=null && cursor.moveToFirst()) {
                getPokemon(cursor);
            }else{
                addPokemon(i);
            }
            cursor.close();
        }

        return view;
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

        habilidades = new ArrayList<>(Arrays.asList(habilidadesStr.split(",")));


        String imgUrl=cursor.getString(cursor.getColumnIndexOrThrow("img_url"));;

        PokemonEntry pokemon=new PokemonEntry(id,nome,tipos,ps,ataque,defesa,ataque_especial,defesa_especial,
                velocidade,habilidades,habilidade_secreta,imgUrl);

        arrayPokemons.add(pokemon);
        Collections.sort(arrayPokemons, (p1, p2) -> Integer.compare(p1.getId(), p2.getId()));
        rcvPokemons.getAdapter().notifyDataSetChanged();
    }

    public void addPokemon(int intId) {
    new Thread(new Runnable() {
        @Override
        public void run() {
                JSONObject jsonObject = httpRequest(intId);
                if (jsonObject != null) {
                    PokemonEntry pokemon = getPokemonEntryFromJson(jsonObject);
                    requireActivity().runOnUiThread(() -> {

                        arrayPokemons.add(pokemon);
                        System.out.println("Encontroa Pokémon #" + intId);
                        Collections.sort(arrayPokemons, (p1, p2) -> Integer.compare(p1.getId(), p2.getId()));
                        rcvPokemons.post(() -> rcvPokemons.getAdapter().notifyDataSetChanged());
                    });
                } else {
                    System.out.println("Falha ao buscar Pokémon #" + intId);
                }
            }



        }).start();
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
                System.out.println("Corpo da resposta: " + jsonObject);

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


        rcvPokemons.setAdapter(new AdapterPokemons(arrayPokemons,getContext(),
                dbHelper,viewModel.getListener(),requireActivity().getSupportFragmentManager()));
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
}

