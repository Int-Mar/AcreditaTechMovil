package com.hygeonix.AcreditaTech.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS = "acredita_sesion";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_NOMBRE = "nombre";
    private static final String KEY_OFICIO = "oficio";

    private final SharedPreferences prefs;

    public SessionManager(Context contexto) {
        prefs = contexto.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void guardarToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    public boolean haySesion() {
        return prefs.getString(KEY_TOKEN, null) != null;
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public void guardarNombre(String nombre) {
        prefs.edit().putString(KEY_NOMBRE, nombre).apply();
    }

    public String getNombre() {
        return prefs.getString(KEY_NOMBRE, "");
    }

    public void guardarOficio(String oficio) {
        prefs.edit().putString(KEY_OFICIO, oficio).apply();
    }

    public String getOficio() {
        return prefs.getString(KEY_OFICIO, "");
    }

    public void cerrarSesion() {
        AuthServicio.cerrarSesion(getToken());
        prefs.edit().clear().apply();
    }
}
