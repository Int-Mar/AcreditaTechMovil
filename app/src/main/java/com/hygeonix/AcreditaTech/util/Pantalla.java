package com.hygeonix.AcreditaTech.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.StringRes;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.controlador.LoginActivity;

public final class Pantalla {

    private Pantalla() { }

    public static String mensaje(Context contexto, Resultado<?> resultado, @StringRes int porDefecto) {
        return contexto.getString(resultado.mensaje != 0 ? resultado.mensaje : porDefecto);
    }

    public static boolean sesionExpirada(Activity activity, Resultado<?> resultado) {
        if (resultado.codigo != Resultado.SIN_SESION) return false;
        irAlLogin(activity);
        Toast.makeText(activity, R.string.error_sesion_expirada, Toast.LENGTH_LONG).show();
        return true;
    }

    public static void irAlLogin(Activity activity) {
        new SessionManager(activity).cerrarSesion();
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    public static void mostrarNombre(Activity activity) {
        TextView txt = activity.findViewById(R.id.txtUserName);
        String nombre = new SessionManager(activity).getNombre();
        if (txt != null && !nombre.isEmpty()) txt.setText(nombre);
    }
}
