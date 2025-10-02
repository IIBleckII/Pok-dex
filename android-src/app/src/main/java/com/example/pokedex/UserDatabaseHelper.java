package com.example.pokedex;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class UserDatabaseHelper extends SQLiteOpenHelper {
    private static final String db_name="Usuarios";
    private static final int db_version = 2;

    public UserDatabaseHelper(Context context){
        super(context,db_name,null,db_version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUserTable="Create table Usuarios("+
                "nome text primary key,"+
                "senha varchar)";
        db.execSQL(createUserTable);

        String createFavoritesTable="Create table Favoritos("+
                "nome_treinador text,"+
                "id_pokemon int," +
                "PRIMARY KEY(nome_treinador, id_pokemon),"+
                "foreign key(nome_treinador) references Usuarios(nome))";
        db.execSQL(createFavoritesTable);

        String createCapturedTable="Create table Capturados("+
                "nome_treinador text,"+
                "id_pokemon int," +
                "PRIMARY KEY(nome_treinador, id_pokemon),"+
                "foreign key(nome_treinador) references Usuarios(nome))";
        db.execSQL(createCapturedTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Usuarios");
        db.execSQL("DROP TABLE IF EXISTS Favoritos");
        db.execSQL("DROP TABLE IF EXISTS Capturados");
        onCreate(db);
    }
    public boolean isUserRegistered(String nome) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("Usuarios",null,"nome = ?",new String[]{nome},null,null,null);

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

    public boolean isCapturedRegistered(String nome, int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("Capturados",null,
                "nome_treinador = ? AND int_pokemon=?",new String[]{nome,String.valueOf(id)},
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
}
