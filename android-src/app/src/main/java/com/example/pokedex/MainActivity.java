package com.example.pokedex;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    ArrayList<PokemonEntry> arrayPokemons;
    RecyclerView rcvPokemons;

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

        rcvPokemons = findViewById(R.id.rcv_pokemon);
        atualizaRV();

        System.out.println("a");
        addPokemon(70);
    }

    public void addPokemon(int intId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject jsonObject = httpRequest(intId);
                PokemonEntry pokemon = getPokemonEntryFromJson(jsonObject);
                runOnUiThread(() -> {
                    arrayPokemons.add(pokemon);
                    rcvPokemons.getAdapter().notifyItemInserted(arrayPokemons.size() - 1);
                });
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

            JSONObject tipos = response.getJSONObject("types");
            JSONObject stats = response.getJSONObject("stats");
            JSONObject abilities = response.getJSONObject("abilities");
            for (int i = 0; i < tipos.length(); i++) {
                pokemonTipos.add((String) ((JSONObject) ((JSONObject) tipos.get(String.valueOf(i))).get("type")).get("name"));
            }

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
                    new ArrayList<String>(Arrays.asList("a", "b", "c")),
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
            ((ViewHolderPokemonEntry)holder).
                    tvwNome.setText(arrayPokemons.get(position).getNome());
        }

        @Override
        public int getItemCount() {
            return arrayPokemons.size();
        }
    }

    private class ViewHolderPokemonEntry extends
            RecyclerView.ViewHolder{
        TextView tvwNome;
        public ViewHolderPokemonEntry(View itemView) {
            super(itemView);
            tvwNome = itemView.findViewById(R.id.pokemon_name);
        }
    }
}


