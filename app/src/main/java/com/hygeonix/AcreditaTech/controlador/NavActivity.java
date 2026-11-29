package com.hygeonix.AcreditaTech.controlador;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import androidx.appcompat.widget.SwitchCompat;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.util.TemaManager;

public class NavActivity {

    // Prepara el menú de abajo que comparten las pantallas. Muestra el nombre del usuario. El botón de
    // opciones abre una ventanita para cambiar entre tema claro y oscuro o cerrar sesión. Los demás botones
    // llevan al inicio, a las guías, a la Pre-Constancia y al perfil, sin volver a abrir la pantalla en la
    // que ya está.
    public static void setupNav(Activity activity) {

        Pantalla.mostrarNombre(activity);

        View navMenu = activity.findViewById(R.id.navMenu);
        if (navMenu != null) {
            navMenu.setOnClickListener(v -> {

                View popupView = LayoutInflater.from(activity).inflate(R.layout.layout_miniopc, null);

                PopupWindow popupWindow = new PopupWindow(
                        popupView,
                        activity.getResources().getDisplayMetrics().widthPixels,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        true
                );

                SwitchCompat switchTheme = popupView.findViewById(R.id.switchTheme);
                switchTheme.setChecked(TemaManager.estaEnOscuro(activity));

                View layoutToggle = popupView.findViewById(R.id.layoutToggleTheme);
                layoutToggle.setOnClickListener(view -> {
                    boolean newState = !switchTheme.isChecked();
                    switchTheme.setChecked(newState);
                    popupWindow.dismiss();
                    TemaManager.guardarTema(activity, newState);
                });

                View layoutLogout = popupView.findViewById(R.id.layoutLogout);
                layoutLogout.setOnClickListener(view -> {
                    popupWindow.dismiss();
                    Pantalla.irAlLogin(activity);
                });

                popupWindow.showAsDropDown(navMenu, 0, -500, Gravity.TOP);
            });
        }

        View navHome = activity.findViewById(R.id.navHome);
        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                if (!(activity instanceof MenuActivity)) {
                    Intent intent = new Intent(activity, MenuActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                }
            });
        }

        View navGuides = activity.findViewById(R.id.navGuides);
        if (navGuides != null) {
            navGuides.setOnClickListener(v -> {
                if (!(activity instanceof GuidesActivity)) {
                    Intent intent = new Intent(activity, GuidesActivity.class);
                    activity.startActivity(intent);
                }
            });
        }

        View navConstancia = activity.findViewById(R.id.navConstancia);
        if (navConstancia != null) {
            navConstancia.setOnClickListener(v -> {
                if (!(activity instanceof ConstanciaActivity)) {
                    Intent intent = new Intent(activity, ConstanciaActivity.class);
                    activity.startActivity(intent);
                }
            });
        }

        View navPerfil = activity.findViewById(R.id.navPerfil);
        if (navPerfil != null) {
            navPerfil.setOnClickListener(v -> {
                if (!(activity instanceof PerfilActivity)) {
                    Intent intent = new Intent(activity, PerfilActivity.class);
                    activity.startActivity(intent);
                }
            });
        }
    }
}
