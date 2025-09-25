package com.example.pokedex;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class UserDatabaseHelper extends SQLiteOpenHelper {
    private static final String db_name="Usuarios";
    private static final int db_version = 1;

    public UserDatabaseHelper(Context context){
        super(context,db_name,null,db_version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUserTable="Create table Usuarios("+
                "nome varchar primary key,"+
                "senha varchar)";
        db.execSQL(createUserTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Usuarios");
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

}
