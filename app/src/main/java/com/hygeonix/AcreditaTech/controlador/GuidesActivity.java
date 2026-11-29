package com.hygeonix.AcreditaTech.controlador;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.servicio.Reglas;

public class GuidesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_guias);

        NavActivity.setupNav(this);

        Button btnVerGuiaTecnico = findViewById(R.id.btnVerGuiaTecnico);
        Button btnVerGuiaOcupacional = findViewById(R.id.btnVerGuiaOcupacional);

        if (btnVerGuiaTecnico != null) {
            btnVerGuiaTecnico.setOnClickListener(v -> {
                Intent intent = new Intent(GuidesActivity.this, DetalleGuiaActivity.class);
                intent.putExtra(DetalleGuiaActivity.EXTRA_TIPO_GUIA, Reglas.TIPO_TECNICA);
                startActivity(intent);
            });
        }

        if (btnVerGuiaOcupacional != null) {
            btnVerGuiaOcupacional.setOnClickListener(v -> {
                Intent intent = new Intent(GuidesActivity.this, DetalleGuiaActivity.class);
                intent.putExtra(DetalleGuiaActivity.EXTRA_TIPO_GUIA, Reglas.TIPO_SALUD);
                startActivity(intent);
            });
        }
    }
}
