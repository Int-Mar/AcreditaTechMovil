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

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private Pantalla() { }

    // Regresa el texto del mensaje que trae el resultado; si no trae ninguno, usa el que se da por defecto.
    public static String mensaje(Context contexto, Resultado<?> resultado, @StringRes int porDefecto) {
        return contexto.getString(resultado.mensaje != 0 ? resultado.mensaje : porDefecto);
    }

    // Revisa si el resultado dice que la sesión ya no sirve. Si es así, manda al usuario al inicio de sesión
    // con un aviso y regresa que sí.
    public static boolean sesionExpirada(Activity activity, Resultado<?> resultado) {
        if (resultado.codigo != Resultado.SIN_SESION) return false;
        irAlLogin(activity);
        Toast.makeText(activity, R.string.error_sesion_expirada, Toast.LENGTH_LONG).show();
        return true;
    }

    // Cierra la sesión y abre la pantalla de inicio de sesión, borrando las pantallas anteriores para que no
    // se pueda regresar con el botón de atrás.
    public static void irAlLogin(Activity activity) {
        new SessionManager(activity).cerrarSesion();
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    // Escribe en la pantalla el nombre del usuario que está guardado en la sesión.
    public static void mostrarNombre(Activity activity) {
        TextView txt = activity.findViewById(R.id.txtUserName);
        String nombre = new SessionManager(activity).getNombre();
        if (txt != null && !nombre.isEmpty()) txt.setText(nombre);
    }
}
