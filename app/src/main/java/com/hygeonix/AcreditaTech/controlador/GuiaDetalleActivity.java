package com.hygeonix.AcreditaTech.controlador;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.util.Reglas;

public class GuiaDetalleActivity extends AppCompatActivity {

    public static final String EXTRA_GUIA = "com.hygeonix.AcreditaTech.EXTRA_GUIA";

    // Al abrir la pantalla, pone el diseño y el menú de abajo y recibe la guía que le mandaron. Si no llegó
    // ninguna, cierra la pantalla; si llegó, la muestra.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guia_detalle);

        NavActivity.setupNav(this);

        Guia guia = IntentCompat.getParcelableExtra(getIntent(), EXTRA_GUIA, Guia.class);
        if (guia == null) {
            finish();
            return;
        }
        mostrar(guia);
    }

    // Llena la pantalla con los datos de la guía: si es técnica o de salud, su código, el tema, el título y
    // el contenido. Si tiene una infografía sugerida la muestra; si no, esconde ese espacio.
    private void mostrar(Guia guia) {
        TextView txtTipo = findViewById(R.id.txtDetalleTipo);
        TextView txtCodigo = findViewById(R.id.txtDetalleCodigo);
        TextView txtTema = findViewById(R.id.txtDetalleTema);
        TextView txtTitulo = findViewById(R.id.txtDetalleTitulo);
        TextView txtContenido = findViewById(R.id.txtDetalleContenido);
        TextView txtInfografia = findViewById(R.id.txtDetalleInfografia);

        txtTipo.setText(guia.getIdTipoEvaluacion() == Reglas.TIPO_SALUD
                ? R.string.guia_ocupacional : R.string.guia_tecnica);
        txtCodigo.setText(getString(R.string.guia_detalle_codigo, guia.getCodigo(), guia.getCodigoTema()));
        txtTema.setText(guia.getTema());
        txtTitulo.setText(guia.getTitulo());
        txtContenido.setText(guia.getContenido());

        String infografia = guia.getInfografia();
        if (infografia != null && !infografia.trim().isEmpty()) {
            txtInfografia.setText(getString(R.string.guia_infografia, infografia.trim()));
            txtInfografia.setVisibility(View.VISIBLE);
        } else {
            txtInfografia.setVisibility(View.GONE);
        }
    }
}
