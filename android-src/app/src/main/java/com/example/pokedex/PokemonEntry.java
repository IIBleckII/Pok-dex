package com.example.pokedex;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class PokemonEntry implements Parcelable {
    int id;
    String nome;
    ArrayList<String> tipos;

    int ps;
    int ataque;
    int defesa;
    int ataque_especial;
    int defesa_especial;
    int velocidade;

    ArrayList<String> habilidades;
    String habilidade_secreta;
    String imgUrl;

    public PokemonEntry(int id, String nome, ArrayList<String> tipos, int ps, int ataque, int defesa, int ataque_especial, int defesa_especial,
                        int velocidade, ArrayList<String> habilidades, String habilidade_secreta, String imgUrl) {
        this.id = id;
        this.nome = nome;
        this.tipos = tipos;
        this.ps = ps;
        this.ataque = ataque;
        this.defesa = defesa;
        this.ataque_especial = ataque_especial;
        this.defesa_especial = defesa_especial;
        this.velocidade = velocidade;
        this.habilidades = habilidades;
        this.imgUrl = imgUrl;
        this.habilidade_secreta=habilidade_secreta;
    }
    protected PokemonEntry(Parcel in) {
        id = in.readInt();
        nome = in.readString();
        tipos = in.createStringArrayList();
        ps = in.readInt();
        ataque = in.readInt();
        defesa = in.readInt();
        ataque_especial = in.readInt();
        defesa_especial = in.readInt();
        velocidade = in.readInt();
        habilidades = in.createStringArrayList();
        habilidade_secreta = in.readString();
        imgUrl = in.readString();
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public ArrayList<String> getTipos() {
        return tipos;
    }

    public int getPs() {
        return ps;
    }

    public int getAtaque() {
        return ataque;
    }

    public int getDefesa() {
        return defesa;
    }

    public int getAtaque_especial() {
        return ataque_especial;
    }

    public int getDefesa_especial() {
        return defesa_especial;
    }

    public int getVelocidade() {
        return velocidade;
    }

    public ArrayList<String> getHabilidades() {
        return habilidades;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public String getHabilidade_secreta() {
        return habilidade_secreta;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(nome);
        dest.writeStringList(tipos);
        dest.writeInt(ps);
        dest.writeInt(ataque);
        dest.writeInt(defesa);
        dest.writeInt(ataque_especial);
        dest.writeInt(defesa_especial);
        dest.writeInt(velocidade);
        dest.writeStringList(habilidades);
        dest.writeString(habilidade_secreta);
        dest.writeString(imgUrl);
    }


    public static final Creator<PokemonEntry> CREATOR = new Creator<PokemonEntry>() {
        @Override
        public PokemonEntry createFromParcel(Parcel in) {
            return new PokemonEntry(in);
        }

        @Override
        public PokemonEntry[] newArray(int size) {
            return new PokemonEntry[size];
        }
    };
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PokemonEntry that = (PokemonEntry) o;
        return id == that.id;
    }
}
