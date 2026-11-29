package com.hygeonix.AcreditaTech.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS = "acredita_sesion";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_NOMBRE = "nombre";
    private static final String KEY_OFICIO = "oficio";

    private final SharedPreferences prefs;

    // Abre el espacio del teléfono donde se guarda la sesión del usuario.
    public SessionManager(Context contexto) {
        prefs = contexto.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // Guarda la llave de sesión en el teléfono.
    public void guardarToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    // Dice si hay una llave de sesión guardada.
    public boolean haySesion() {
        return prefs.getString(KEY_TOKEN, null) != null;
    }

    // Regresa la llave de sesión guardada, o vacío si no hay.
    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    // Guarda el nombre del usuario para mostrarlo en las pantallas.
    public void guardarNombre(String nombre) {
        prefs.edit().putString(KEY_NOMBRE, nombre).apply();
    }

    // Regresa el nombre guardado del usuario.
    public String getNombre() {
        return prefs.getString(KEY_NOMBRE, "");
    }

    // Guarda el oficio del usuario.
    public void guardarOficio(String oficio) {
        prefs.edit().putString(KEY_OFICIO, oficio).apply();
    }

    // Regresa el oficio guardado del usuario.
    public String getOficio() {
        return prefs.getString(KEY_OFICIO, "");
    }

    // Cierra la sesión y borra todo lo que estaba guardado de ella en el teléfono.
    public void cerrarSesion() {
        AuthServicio.cerrarSesion(getToken());
        prefs.edit().clear().apply();
    }
}
