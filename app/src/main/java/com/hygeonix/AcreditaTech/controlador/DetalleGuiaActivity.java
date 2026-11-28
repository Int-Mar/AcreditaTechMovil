package com.hygeonix.AcreditaTech.controlador;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.adaptador.GuiaAdapter;
import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.repository.GuiaRepository;
import com.hygeonix.AcreditaTech.servicio.Reglas;
import com.hygeonix.AcreditaTech.servicio.Resultado;
import com.hygeonix.AcreditaTech.util.Pantalla;

import java.util.List;

/**
 * Lista de guías de un tipo (técnica u ocupacional) del oficio del trabajador,
 * una tarjeta por guía en un RecyclerView. Al tocar una tarjeta se abre
 * GuiaDetalleActivity con la guía completa (Parcelable).
 */
public class DetalleGuiaActivity extends AppCompatActivity {

    /** Extra con el tipo de guía: Reglas.TIPO_TECNICA o Reglas.TIPO_SALUD. */
    public static final String EXTRA_TIPO_GUIA = "com.hygeonix.AcreditaTech.EXTRA_TIPO_GUIA";

    private TextView txtEstado;
    private RecyclerView listaGuias;
    private GuiaAdapter adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalleguia);

        NavActivity.setupNav(this);

        int tipo = getIntent().getIntExtra(EXTRA_TIPO_GUIA, Reglas.TIPO_TECNICA);
        boolean esSalud = tipo == Reglas.TIPO_SALUD;

        TextView txtSubtipo = findViewById(R.id.txtGuideSubtype);
        txtSubtipo.setText(esSalud ? R.string.guia_ocupacional : R.string.guia_tecnica);

        TextView txtTitulo = findViewById(R.id.txtGuideTitleHeader);
        txtTitulo.setText(esSalud ? R.string.guias_salud_titulo : R.string.guias_tecnicas_titulo);

        txtEstado = findViewById(R.id.txtGuiasEstado);
        listaGuias = findViewById(R.id.recyclerGuias);

        // Al tocar una guía: Intent explícito con el objeto completo
        adaptador = new GuiaAdapter(this::abrirGuia);
        listaGuias.setLayoutManager(new LinearLayoutManager(this));
        listaGuias.setHasFixedSize(true);
        listaGuias.setAdapter(adaptador);

        cargarGuias(tipo);
    }

    private void cargarGuias(int tipo) {
        new GuiaRepository(this).obtenerGuias(tipo, new GuiaRepository.Respuesta() {
            @Override
            public void alTerminar(@NonNull List<Guia> guias) {
                if (isFinishing() || isDestroyed()) return;
                if (guias.isEmpty()) {
                    mostrarMensaje(getString(R.string.guias_vacias));
                    return;
                }
                adaptador.submitList(guias);
                txtEstado.setVisibility(View.GONE);
                listaGuias.setVisibility(View.VISIBLE);
            }

            @Override
            public void alFallar(@NonNull Resultado<?> resultado) {
                if (isFinishing() || isDestroyed()) return;
                if (Pantalla.sesionExpirada(DetalleGuiaActivity.this, resultado)) return;
                mostrarMensaje(Pantalla.mensaje(DetalleGuiaActivity.this, resultado, R.string.error_interno));
            }
        });
    }

    /** Abre la guía tocada. No se vuelve a consultar la base: va el objeto entero. */
    private void abrirGuia(@NonNull Guia guia) {
        Intent intent = new Intent(this, GuiaDetalleActivity.class);
        intent.putExtra(GuiaDetalleActivity.EXTRA_GUIA, guia);
        startActivity(intent);
    }

    private void mostrarMensaje(String mensaje) {
        listaGuias.setVisibility(View.GONE);
        txtEstado.setText(mensaje);
        txtEstado.setVisibility(View.VISIBLE);
    }
}
