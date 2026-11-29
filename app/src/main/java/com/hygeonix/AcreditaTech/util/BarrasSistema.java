package com.hygeonix.AcreditaTech.util;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.hygeonix.AcreditaTech.R;

public final class BarrasSistema {

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private BarrasSistema() { }

    // Hace que la pantalla use todo el espacio, incluso detrás de la barra de arriba y la de abajo del
    // teléfono. Pinta ese fondo con el color del encabezado y agrega el espacio justo para que nada quede
    // tapado por las barras ni por el teclado. Solo lo hace una vez por pantalla.
    public static void aplicar(Activity activity) {
        View contenido = activity.findViewById(android.R.id.content);
        if (contenido == null || contenido.getTag(R.id.barras_sistema_aplicadas) != null) {
            return;
        }
        contenido.setTag(R.id.barras_sistema_aplicadas, Boolean.TRUE);

        Window window = activity.getWindow();
        int colorBarras = colorEncabezado(activity);

        WindowCompat.setDecorFitsSystemWindows(window, false);
        if (Build.VERSION.SDK_INT < 35) {
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(false);
        }

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(window, window.getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);

        contenido.setBackgroundColor(colorBarras);

        ViewCompat.setOnApplyWindowInsetsListener(contenido, (v, insets) -> {
            Insets barras = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets teclado = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(barras.left, barras.top, barras.right,
                    Math.max(barras.bottom, teclado.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(contenido);
    }

    // Busca el color del encabezado del tema actual, claro u oscuro. Si no lo encuentra, usa el color de
    // encabezado por defecto.
    private static int colorEncabezado(Activity activity) {
        TypedValue valor = new TypedValue();
        if (activity.getTheme().resolveAttribute(R.attr.appHeaderColor, valor, true)
                && valor.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && valor.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return valor.data;
        }
        return activity.getResources().getColor(R.color.header_bg, activity.getTheme());
    }
}
