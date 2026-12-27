package com.example.cifras;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/** Opções escolhidas pelo utilizador nas definições. */
public class Preferencias {

    private static final String FICHEIRO = "preferencias";
    private static final String TEMA = "tema";
    private static final String ANIMACAO = "animacao";
    private static final String MAIUSCULAS = "maiusculas";
    private static final String LEMBRAR = "lembrar";
    private static final String ULTIMO_ALGORITMO = "ultimoAlgoritmo";
    private static final String ULTIMO_MODO_CIFRAR = "ultimoModoCifrar";
    private static final String SOLUCOES_ANAGRAMA = "solucoesAnagrama";

    private final SharedPreferences dados;

    public Preferencias(Context context) {
        this.dados = context.getApplicationContext().getSharedPreferences(FICHEIRO, Context.MODE_PRIVATE);
    }

    /** Um dos valores AppCompatDelegate.MODE_NIGHT_*. */
    public int getTema() {
        return this.dados.getInt(TEMA, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public void setTema(int tema) {
        this.dados.edit().putInt(TEMA, tema).apply();
    }

    /** Se o resultado deve aparecer letra a letra, com letras aleatórias pelo meio. */
    public boolean temAnimacao() {
        return this.dados.getBoolean(ANIMACAO, true);
    }

    public void setAnimacao(boolean ativa) {
        this.dados.edit().putBoolean(ANIMACAO, ativa).apply();
    }

    public boolean temMaiusculas() {
        return this.dados.getBoolean(MAIUSCULAS, false);
    }

    public void setMaiusculas(boolean ativa) {
        this.dados.edit().putBoolean(MAIUSCULAS, ativa).apply();
    }

    /** Se a app deve abrir com o algoritmo e o modo usados da última vez. */
    public boolean temLembrar() {
        return this.dados.getBoolean(LEMBRAR, false);
    }

    public void setLembrar(boolean ativa) {
        this.dados.edit().putBoolean(LEMBRAR, ativa).apply();
    }

    /** O último algoritmo escolhido, ou "" se ainda não houve nenhum. */
    public String getUltimoAlgoritmo() {
        return this.dados.getString(ULTIMO_ALGORITMO, "");
    }

    public void setUltimoAlgoritmo(String algoritmo) {
        this.dados.edit().putString(ULTIMO_ALGORITMO, algoritmo).apply();
    }

    public boolean isUltimoModoCifrar() {
        return this.dados.getBoolean(ULTIMO_MODO_CIFRAR, false);
    }

    public void setUltimoModoCifrar(boolean cifrar) {
        this.dados.edit().putBoolean(ULTIMO_MODO_CIFRAR, cifrar).apply();
    }

    public int getSolucoesAnagrama() {
        return this.dados.getInt(SOLUCOES_ANAGRAMA, Anagrama.SOLUCOES_PADRAO);
    }

    public void setSolucoesAnagrama(int quantas) {
        this.dados.edit().putInt(SOLUCOES_ANAGRAMA, quantas).apply();
    }
}
