package com.hygeonix.AcreditaTech.controlador;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.servicio.Reglas;

/**
 * Una guía completa. La recibe como objeto Guia (Parcelable) en el Intent que
 * manda DetalleGuiaActivity; no consulta la base de datos.
 */
public class GuiaDetalleActivity extends AppCompatActivity {

    /** Extra con la guía (objeto Guia, Parcelable). */
    public static final String EXTRA_GUIA = "com.hygeonix.AcreditaTech.EXTRA_GUIA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guia_detalle);

        NavActivity.setupNav(this);

        // IntentCompat funciona igual en Android 7 y en las versiones nuevas
        Guia guia = IntentCompat.getParcelableExtra(getIntent(), EXTRA_GUIA, Guia.class);
        if (guia == null) {
            finish(); // si no llegó la guía, se regresa sin tronar
            return;
        }
        mostrar(guia);
    }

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
