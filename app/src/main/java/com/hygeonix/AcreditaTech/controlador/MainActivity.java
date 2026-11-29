package com.hygeonix.AcreditaTech.controlador;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.util.AuthServicio;
import com.hygeonix.AcreditaTech.util.SessionManager;

public class MainActivity extends AppCompatActivity {

    // Muestra la pantalla de bienvenida por dos segundos. Luego revisa si hay una sesión activa: si la hay,
    // abre el menú; si no, borra lo que quedara guardado y abre los términos y condiciones.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_inicio);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager sesion = new SessionManager(this);
            boolean haySesion = AuthServicio.sesionActiva(sesion.getToken());
            if (!haySesion) sesion.cerrarSesion();
            Class<?> siguiente = haySesion ? MenuActivity.class : TermsActivity.class;
            startActivity(new Intent(MainActivity.this, siguiente));
            finish();
        }, 2000);
    }
}
