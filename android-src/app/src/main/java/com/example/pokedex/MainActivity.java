package com.example.pokedex;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import kotlin.coroutines.CoroutineContext;

public class MainActivity extends AppCompatActivity {

    ArrayList<PokemonEntry> arrayPokemons;
    RecyclerView rcvPokemons;
    String name;
    UserDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        dbHelper = new UserDatabaseHelper(this);
        Intent intent = getIntent();
        name=intent.getStringExtra("name");

        rcvPokemons = findViewById(R.id.rcv_pokemon);
        atualizaRV();

        for(int i=1;i<10;i++){
            addPokemon(i);

        }
    }

    public void addPokemon(int intId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Cursor cursor=dbHelper.getPokemon(intId);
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


                    habilidades = new ArrayList<>(Arrays.asList(habilidadesStr.split(",")));


                    String imgUrl=cursor.getString(cursor.getColumnIndexOrThrow("img_url"));;
                    arrayPokemons.add(new PokemonEntry(id,nome,tipos,ps,ataque,defesa,ataque_especial,defesa_especial,
                            velocidade,habilidades,imgUrl));
                    Collections.sort(arrayPokemons, (p1, p2) -> Integer.compare(p1.getId(), p2.getId()));
                    rcvPokemons.getAdapter().notifyDataSetChanged();
                }else {
                    JSONObject jsonObject = httpRequest(intId);
                    if (jsonObject != null) {
                        PokemonEntry pokemon = getPokemonEntryFromJson(jsonObject);
                        runOnUiThread(() -> {
                            arrayPokemons.add(pokemon);
                            System.out.println("Encontroa Pokémon #" + intId);
                            Collections.sort(arrayPokemons, (p1, p2) -> Integer.compare(p1.getId(), p2.getId()));
                            rcvPokemons.getAdapter().notifyDataSetChanged();
                        });
                    } else {
                        System.out.println("Falha ao buscar Pokémon #" + intId);
                    }
                }
                cursor.close();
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
        arrayPokemons = new ArrayList<>();

        rcvPokemons.setAdapter(new AdapterPokemons(arrayPokemons));
        RecyclerView.LayoutManager manager =
                new LinearLayoutManager(this,
                        LinearLayoutManager.VERTICAL,
                        false);
        rcvPokemons.setLayoutManager(manager);

        /*
        String strSql = "SELECT * FROM disciplinas";

        Cursor cursor = database.rawQuery(strSql, null);

        try {
            int intColunaID = cursor.getColumnIndex("id");
            int intColunaNome = cursor.getColumnIndex("nome");
            int intColunaProfessor = cursor.getColumnIndex("professor");
            int intColunaAulas = cursor.getColumnIndex("aulas");

            cursor.moveToFirst();
            do {
                //Alimenta o array do RV
                String strNome = cursor.getString(intColunaNome);
                String strProfesspr = cursor.getString(intColunaProfessor);
                int intId = cursor.getInt(intColunaID);
                int intAulas = cursor.getInt(intColunaAulas);
                Disciplinas disciplinas = new Disciplinas(intId, strNome, strProfesspr, intAulas);
                arrayPokemons.add(disciplinas);
            } while (cursor.moveToNext());

        }catch (Exception e){
            Toast.makeText(this, "Nenhum registro encontrado", Toast.LENGTH_SHORT).show();
        }finally {
            //Destroi a comunicação com o banco
            cursor.close();
            //database.close();
        }

         */
    }

    public PokemonEntry getPokemonEntryFromJson(JSONObject response) {
        try {
            ArrayList<String> pokemonTipos = new ArrayList();
            ArrayList<String> pokemonHabilidades = new ArrayList();

            JSONArray tipos = response.getJSONArray("types");
            JSONArray stats = response.getJSONArray("stats");
            JSONArray abilities = response.getJSONArray("abilities");
            for (int i = 0; i < tipos.length(); i++) {
                pokemonTipos.add((String) ((JSONObject) tipos.getJSONObject(i).get("type")).get("name"));
            }
            for (int i = 0; i < abilities.length(); i++) {
                pokemonHabilidades.add((String) ((JSONObject) abilities.getJSONObject(i).get("ability")).get("name"));
            }

            dbHelper.registerPokemon( String.valueOf(response.getInt("id")),
                    response.getString("name"),
                    pokemonTipos,
                    String.valueOf(stats.getJSONObject(0).getInt("base_stat")),
                    String.valueOf(stats.getJSONObject(1).getInt("base_stat")),
                    String.valueOf(stats.getJSONObject(3).getInt("base_stat")),
                    String.valueOf(stats.getJSONObject(2).getInt("base_stat")),
                    String.valueOf(stats.getJSONObject(4).getInt("base_stat")),
                    String.valueOf(stats.getJSONObject(5).getInt("base_stat")),
                    pokemonHabilidades,
                    response.getJSONObject("sprites").getString("front_default"));
            return new PokemonEntry(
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
                    response.getJSONObject("sprites").getString("front_default")
            );
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    private class AdapterPokemons extends
            RecyclerView.Adapter {
        ArrayList<PokemonEntry> arrayPokemons;

        public AdapterPokemons(ArrayList<PokemonEntry> arrayPokemons) {
            this.arrayPokemons = arrayPokemons;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(
                    getApplicationContext()).inflate(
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
            ViewHolderPokemonEntry viewHolder=((ViewHolderPokemonEntry)holder);
            viewHolder.tvwNome.setText(pokemon.getNome().substring(0, 1).toUpperCase() + pokemon.getNome().substring(1).toLowerCase());
            Glide.with(MainActivity.this).load(pokemon.getImgUrl()).into(viewHolder.imgSprite);
            viewHolder.tvwId.setText("#" + String.valueOf(pokemon.getId()));
            viewHolder.btnCaptured.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton btnCaptured, boolean is_checked) {
                    if(is_checked){
                        dbHelper.registerCaptured(name, pokemon.getId());
                    }else {
                        dbHelper.deleteCaptured(name,pokemon.getId());
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return arrayPokemons.size();
        }
    }

    private class ViewHolderPokemonEntry extends
            RecyclerView.ViewHolder{
        TextView tvwNome;
        TextView tvwId;
        ImageView imgSprite;
        Switch btnCaptured;
        public ViewHolderPokemonEntry(View itemView) {
            super(itemView);
            imgSprite = itemView.findViewById(R.id.img_sprite);
            tvwNome = itemView.findViewById(R.id.pokemon_name);
            tvwId = itemView.findViewById(R.id.tvw_id);
            btnCaptured=itemView.findViewById(R.id.btn_captured);
        }
    }
}


