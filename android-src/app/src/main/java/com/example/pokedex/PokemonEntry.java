package com.example.pokedex;

import java.util.List;

public class PokemonEntry {
    int id;
    String nome;
    List<PokemonTipos> tipos;

    int ps;
    int ataque;
    int defesa;
    int ataque_especial;
    int defesa_especial;
    int velocidade;

    String habilidade;
    String imgUrl;

    public PokemonEntry(int id, String nome, List<PokemonTipos> tipos, int ps, int ataque, int defesa, int ataque_especial, int defesa_especial, int velocidade, String habilidade, String imgUrl) {
        this.id = id;
        this.nome = nome;
        this.tipos = tipos;
        this.ps = ps;
        this.ataque = ataque;
        this.defesa = defesa;
        this.ataque_especial = ataque_especial;
        this.defesa_especial = defesa_especial;
        this.velocidade = velocidade;
        this.habilidade = habilidade;
        this.imgUrl = imgUrl;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public List<PokemonTipos> getTipos() {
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

    public String getHabilidade() {
        return habilidade;
    }

    public String getImgUrl() {
        return imgUrl;
    }
}
