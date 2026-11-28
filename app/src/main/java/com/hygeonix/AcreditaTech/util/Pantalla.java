package com.hygeonix.AcreditaTech.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.StringRes;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.controlador.LoginActivity;
import com.hygeonix.AcreditaTech.servicio.Resultado;

/** Ayudas comunes para las pantallas que llaman a los servicios. */
public final class Pantalla {

    private Pantalla() { }

    /** Texto del mensaje que regresó el servicio, o el de por defecto si no trae. */
    public static String mensaje(Context contexto, Resultado<?> resultado, @StringRes int porDefecto) {
        return contexto.getString(resultado.mensaje != 0 ? resultado.mensaje : porDefecto);
    }

    /**
     * Si el servicio respondió 401 (no hay sesión o ya venció), borra la sesión
     * y regresa al login. Regresa true si se manejó.
     */
    public static boolean sesionExpirada(Activity activity, Resultado<?> resultado) {
        if (resultado.codigo != Resultado.SIN_SESION) return false;
        irAlLogin(activity);
        Toast.makeText(activity, R.string.error_sesion_expirada, Toast.LENGTH_LONG).show();
        return true;
    }

    /** Cierra la sesión y abre el login sin dejar pantallas atrás. */
    public static void irAlLogin(Activity activity) {
        new SessionManager(activity).cerrarSesion();
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    /** Pone el nombre guardado del trabajador en el encabezado (txtUserName) si la pantalla lo tiene. */
    public static void mostrarNombre(Activity activity) {
        TextView txt = activity.findViewById(R.id.txtUserName);
        String nombre = new SessionManager(activity).getNombre();
        if (txt != null && !nombre.isEmpty()) txt.setText(nombre);
    }
}
