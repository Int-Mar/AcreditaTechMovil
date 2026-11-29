package com.hygeonix.AcreditaTech.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;

public class TemaManager {

    private static final String PREFS = "acredita_tema";
    private static final String KEY_MODO = "modo_noche";

    private TemaManager() { }

    public static void aplicarTemaGuardado(Context contexto) {
        int modo = prefs(contexto).getInt(KEY_MODO, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(modo);
    }

    public static void guardarTema(Context contexto, boolean oscuro) {
        int modo = oscuro ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
        prefs(contexto).edit().putInt(KEY_MODO, modo).apply();
        AppCompatDelegate.setDefaultNightMode(modo);
    }

    public static boolean estaEnOscuro(Context contexto) {
        int uiMode = contexto.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static SharedPreferences prefs(Context contexto) {
        return contexto.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
