package com.example.cifras;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

public class CifrasApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Aqui e não numa activity, para o tema estar certo seja qual for o ecrã que abre primeiro
        AppCompatDelegate.setDefaultNightMode(new Preferencias(this).getTema());
    }
}
