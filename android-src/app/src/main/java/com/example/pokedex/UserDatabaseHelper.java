package com.example.pokedex;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class UserDatabaseHelper extends SQLiteOpenHelper {
    private static final String db_name="Usuarios";
    private static final int db_version = 6;

    public UserDatabaseHelper(Context context){
        super(context,db_name,null,db_version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable="Create table Usuarios("+
                "nome text not null primary key,"+
                "senha text not null)";
        db.execSQL(createUsersTable);

        String createPokemonsTable="Create table Pokemons("+
                "id int not null primary key,"+
                "nome text not null," +
                "ps int not null," +
                "ataque int not null," +
                "ataque_especial int not null," +
                "defesa int not null," +
                "defesa_especial int not null," +
                "velocidade int not null," +
                "img_url text not null)";
        db.execSQL(createPokemonsTable);

        String createTypesTable="Create table Tipos("+
                "nome text not null primary key)";
        db.execSQL(createTypesTable);

        String createAbilitiesTable="Create table Habilidades("+
                "nome text not null primary key)";
        db.execSQL(createAbilitiesTable);

        String createPokemonTypeTable="Create table Pokemon_Tipo("+
                "nome_tipo text not null,"+
                "id_pokemon int not null," +
                "PRIMARY KEY(nome_tipo, id_pokemon),"+
                "foreign key(nome_tipo) references Tipos(nome)," +
                "foreign key(id_pokemon) references Pokemons(id))";
        db.execSQL(createPokemonTypeTable);

        String createPokemonAbilityTable="Create table Pokemon_Habilidade("+
                "nome_habilidade text not null,"+
                "secreta boolean not null,"+
                "id_pokemon int not null," +
                "PRIMARY KEY(nome_habilidade, id_pokemon),"+
                "foreign key(nome_habilidade) references Habilidades(nome)," +
                "foreign key(id_pokemon) references Pokemons(id))";
        db.execSQL(createPokemonAbilityTable);

        String createFavoritesTable="Create table Favoritos("+
                "nome_treinador text not null,"+
                "id_pokemon int not null," +
                "PRIMARY KEY(nome_treinador, id_pokemon),"+
                "foreign key(nome_treinador) references Usuarios(nome)," +
                "foreign key(id_pokemon) references Pokemons(id))";
        db.execSQL(createFavoritesTable);

        String createCapturedTable="Create table Capturados("+
                "nome_treinador text not null,"+
                "id_pokemon int not null," +
                "PRIMARY KEY(nome_treinador, id_pokemon),"+
                "foreign key(nome_treinador) references Usuarios(nome)," +
                "foreign key(id_pokemon) references Pokemons(id))";
        db.execSQL(createCapturedTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Usuarios");
        db.execSQL("DROP TABLE IF EXISTS Favoritos");
        db.execSQL("DROP TABLE IF EXISTS Capturados");
        db.execSQL("DROP TABLE IF EXISTS Pokemons");
        db.execSQL("DROP TABLE IF EXISTS Pokemon_Tipo");
        db.execSQL("DROP TABLE IF EXISTS Pokemon_Habilidade");
        db.execSQL("DROP TABLE IF EXISTS Habilidades");
        db.execSQL("DROP TABLE IF EXISTS Tipos");
        onCreate(db);
    }
    public boolean isUserRegistered(String nome) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("Usuarios",null,"nome =?",new String[]{nome},null,null,null);

        boolean isRegistered = cursor.moveToFirst();
        cursor.close();
        return isRegistered;
    }
    public boolean isPasswordUserCorrect(String nome,String senha) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("Usuarios",null,"nome =? and senha=?",new String[]{nome,senha},null,null,null);

        boolean isRegistered = cursor.moveToFirst();
        cursor.close();
        return isRegistered;
    }

    public boolean registerUser(String nome, String senha) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nome", nome);
        values.put("senha", senha);

        long result = db.insert("Usuarios", null, values);
        return result != -1;
    }
    public int totalFavoritesRegistered(String nome) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("Favoritos",null,
                "nome_treinador = ?"
                ,new String[]{nome},null,null,null);

        int total = cursor.getCount();
        cursor.close();
        return total;
    }


    public boolean isFavoriteRegistered(String nome,int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("Favoritos",null,
                "nome_treinador = ? AND id_pokemon= ?"
                ,new String[]{nome,String.valueOf(id)},null,null,null);

        boolean isRegistered = cursor.moveToFirst();
        cursor.close();
        return isRegistered;
    }

    public boolean registerFavorite(String nome, int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nome_treinador", nome);
        values.put("id_pokemon", id);

        long result = db.insert("Favoritos", null, values);
        return result != -1;
    }
    public void deleteFavorite(String nome,int id){
        SQLiteDatabase db = this.getWritableDatabase();

        String[] values = new String[]{nome,String.valueOf(id)};

        db.delete("Favoritos", "nome_treinador=? and id_pokemon=?",values);

    }
    public int totalCapturedRegistered(String nome) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("Capturados",null,
                "nome_treinador = ?"
                ,new String[]{nome},null,null,null);

        int total = cursor.getCount();
        cursor.close();
        return total;
    }
    public boolean isCapturedRegistered(String nome, int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("Capturados",null,
                "nome_treinador = ? AND id_pokemon=?",new String[]{nome,String.valueOf(id)},
                null,null,null);

        boolean isRegistered = cursor.moveToFirst();
        cursor.close();
        return isRegistered;
    }

    public boolean registerCaptured(String nome, int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nome_treinador", nome);
        values.put("id_pokemon", id);

        long result = db.insert("Capturados", null, values);
        return result != -1;
    }

    public void deleteCaptured(String nome,int id){
        SQLiteDatabase db = this.getWritableDatabase();

        String[] values = new String[]{nome,String.valueOf(id)};

        db.delete("Capturados", "nome_treinador=? and id_pokemon=?",values);

    }
    public boolean isTypeRegistered(String nome) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("Tipos",null,"nome = ?",new String[]{nome},null,null,null);

        boolean isRegistered = cursor.moveToFirst();
        cursor.close();
        return isRegistered;
    }

    public boolean registerType(String nome) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nome", nome);

        long result = db.insertWithOnConflict("Tipos", null, values,SQLiteDatabase.CONFLICT_IGNORE);
        return result != -1;
    }
    public boolean isAbilityRegistered(String nome) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("Habilidades",null,"nome =?",new String[]{nome},null,null,null);

        boolean isRegistered = cursor.moveToFirst();
        cursor.close();
        return isRegistered;
    }

    public boolean registerAbility(String nome) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nome", nome);

        long result = db.insertWithOnConflict("Habilidades", null, values,SQLiteDatabase.CONFLICT_IGNORE);
        return result != -1;
    }

//    public boolean isPokemonRegistered(String id) {
//        SQLiteDatabase db = this.getReadableDatabase();
//        Cursor cursor = db.query("Pokemons",null,"id =?",new String[]{id},null,null,null);
//
//        boolean isRegistered = cursor.moveToFirst();
//        cursor.close();
//        return isRegistered;
//    }
    public boolean registerPokemon(String id, String nome, ArrayList<String> tipos, String ps, String ataque, String ataque_especial, String defesa,
                                   String defesa_especial, String velocidade,
                                   ArrayList<String> habilidades,String hiddenAbility,String img_url) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valuesPokemon = new ContentValues();
        valuesPokemon.put("id", id);
        valuesPokemon.put("nome", nome);
        valuesPokemon.put("ps", ps);
        valuesPokemon.put("ataque", ataque);
        valuesPokemon.put("ataque_especial", ataque_especial);
        valuesPokemon.put("defesa", defesa);
        valuesPokemon.put("defesa_especial", defesa_especial);
        valuesPokemon.put("velocidade", velocidade);
        valuesPokemon.put("img_url", img_url);

        long result = db.insert("Pokemons", null, valuesPokemon);

        for(int i=0; i<tipos.size();i++){
            ContentValues valuesPokemonTipo = new ContentValues();

            valuesPokemonTipo.put("id_pokemon", id);
            valuesPokemonTipo.put("nome_tipo", tipos.get(i));



            if(!isTypeRegistered(tipos.get(i))){

                registerType(tipos.get(i));

            }

            long result1 = db.insert("Pokemon_Tipo", null, valuesPokemonTipo);

        }

        for(int i=0; i<habilidades.size();i++){
            ContentValues valuesPokemonHabilidade = new ContentValues();

            valuesPokemonHabilidade.put("id_pokemon", id);
            valuesPokemonHabilidade.put("nome_habilidade", habilidades.get(i));
            valuesPokemonHabilidade.put("secreta", false);

            if(!isAbilityRegistered(habilidades.get(i))){
                registerAbility(habilidades.get(i));
            }

            long result2 = db.insert("Pokemon_Habilidade", null, valuesPokemonHabilidade);
        }
        if(hiddenAbility!=""){
            ContentValues valuesPokemonHabilidade = new ContentValues();

            valuesPokemonHabilidade.put("id_pokemon", id);
            valuesPokemonHabilidade.put("nome_habilidade", hiddenAbility);
            valuesPokemonHabilidade.put("secreta", true);

            if(!isAbilityRegistered(hiddenAbility)){
                registerAbility(hiddenAbility);
            }

            long result2 = db.insert("Pokemon_Habilidade", null, valuesPokemonHabilidade);
        }

        return result != -1;
    }
    public Cursor getPokemon(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT \n" +
                "    P.id, \n" +
                "    P.nome, \n" +
                "    P.ps, \n" +
                "    P.ataque, \n" +
                "    P.ataque_especial,\n" +
                "    P.defesa, \n" +
                "    P.defesa_especial, \n" +
                "    P.velocidade, \n" +
                "    P.img_url,\n" +
                "    GROUP_CONCAT(DISTINCT T.nome) AS tipos,\n" +
                "    GROUP_CONCAT(DISTINCT CASE WHEN PH.secreta = false THEN H.nome END) AS habilidades,\n" +
                "    GROUP_CONCAT(DISTINCT CASE WHEN PH.secreta = true THEN H.nome END) AS habilidade_secreta\n" +
                "FROM Pokemons P\n" +
                "LEFT JOIN Pokemon_Tipo PT ON P.id = PT.id_pokemon\n" +
                "LEFT JOIN Tipos T ON PT.nome_tipo = T.nome\n" +
                "LEFT JOIN Pokemon_Habilidade PH ON P.id = PH.id_pokemon\n" +
                "LEFT JOIN Habilidades H ON PH.nome_habilidade = H.nome\n" +
                "WHERE P.id = ?\n" +
                "GROUP BY \n" +
                "    P.id, P.nome, P.ps, P.ataque, P.ataque_especial,\n" +
                "    P.defesa, P.defesa_especial, P.velocidade, P.img_url;\n";
        Cursor cursor = db.rawQuery(query,new String[]{String.valueOf(id)});

        return cursor;
    }


    public Cursor getPokemonFavorite(int intRow, String nome) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query= "SELECT P.id, P.nome, P.ps, P.ataque, P.ataque_especial, " +
                "P.defesa, P.defesa_especial, P.velocidade, P.img_url, " +
                "GROUP_CONCAT(DISTINCT T.nome) AS tipos, " +
                "GROUP_CONCAT(DISTINCT CASE WHEN PH.secreta = false THEN H.nome END) AS habilidades,\n" +
                "GROUP_CONCAT(DISTINCT CASE WHEN PH.secreta = true THEN H.nome END) AS habilidade_secreta\n" +
                "FROM Pokemons P " +
                "INNER JOIN Favoritos F ON P.id = F.id_pokemon " +
                "LEFT JOIN Pokemon_Tipo PT ON P.id = PT.id_pokemon " +
                "LEFT JOIN Tipos T ON PT.nome_tipo = T.nome " +
                "LEFT JOIN Pokemon_Habilidade PH ON P.id = PH.id_pokemon " +
                "LEFT JOIN Habilidades H ON PH.nome_habilidade = H.nome " +
                "WHERE F.nome_treinador = ? " +
                "GROUP BY P.id, P.nome, P.ps, P.ataque, P.ataque_especial, " +
                "P.defesa, P.defesa_especial, P.velocidade, P.img_url " +
                "ORDER BY F.id_pokemon ASC";
        Cursor cursor = db.rawQuery(query,new String[]{nome});
        cursor.moveToPosition(intRow);
        return cursor;
    }

    public Cursor getPokemonCaptured(int intRow, String nome) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query= "SELECT P.id, P.nome, P.ps, P.ataque, P.ataque_especial, " +
                "P.defesa, P.defesa_especial, P.velocidade, P.img_url, " +
                "GROUP_CONCAT(DISTINCT T.nome) AS tipos, " +
                "GROUP_CONCAT(DISTINCT CASE WHEN PH.secreta = false THEN H.nome END) AS habilidades,\n" +
                "GROUP_CONCAT(DISTINCT CASE WHEN PH.secreta = true THEN H.nome END) AS habilidade_secreta\n" +
                "FROM Pokemons P " +
                "INNER JOIN Capturados C ON P.id = C.id_pokemon " +
                "LEFT JOIN Pokemon_Tipo PT ON P.id = PT.id_pokemon " +
                "LEFT JOIN Tipos T ON PT.nome_tipo = T.nome " +
                "LEFT JOIN Pokemon_Habilidade PH ON P.id = PH.id_pokemon " +
                "LEFT JOIN Habilidades H ON PH.nome_habilidade = H.nome " +
                "WHERE C.nome_treinador = ? " +
                "GROUP BY P.id, P.nome, P.ps, P.ataque, P.ataque_especial, " +
                "P.defesa, P.defesa_especial, P.velocidade, P.img_url " +
                "ORDER BY C.id_pokemon ASC";
        Cursor cursor = db.rawQuery(query,new String[]{nome});

        cursor.moveToPosition(intRow);
        return cursor;
    }
}
