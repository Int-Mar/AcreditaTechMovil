package com.hygeonix.AcreditaTech.controlador;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.adaptador.GuiaAdapter;
import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.util.GuiaRepository;
import com.hygeonix.AcreditaTech.util.Reglas;
import com.hygeonix.AcreditaTech.util.Resultado;
import com.hygeonix.AcreditaTech.util.Pantalla;

import java.util.List;

public class DetalleGuiaActivity extends AppCompatActivity {

    public static final String EXTRA_TIPO_GUIA = "com.hygeonix.AcreditaTech.EXTRA_TIPO_GUIA";

    private TextView txtEstado;
    private RecyclerView listaGuias;
    private GuiaAdapter adaptador;

    // Al abrir la lista de guías, revisa si se pidieron las técnicas o las de salud y pone el título que
    // toca. Prepara la lista con qué hacer al tocar una guía y al tocar su estrella, y luego carga las guías.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_guias);

        NavActivity.setupNav(this);

        int tipo = getIntent().getIntExtra(EXTRA_TIPO_GUIA, Reglas.TIPO_TECNICA);
        boolean esSalud = tipo == Reglas.TIPO_SALUD;

        TextView txtSubtipo = findViewById(R.id.txtGuideSubtype);
        txtSubtipo.setText(esSalud ? R.string.guia_ocupacional : R.string.guia_tecnica);

        TextView txtTitulo = findViewById(R.id.txtGuideTitleHeader);
        txtTitulo.setText(esSalud ? R.string.guias_salud_titulo : R.string.guias_tecnicas_titulo);

        txtEstado = findViewById(R.id.txtGuiasEstado);
        listaGuias = findViewById(R.id.recyclerGuias);

        adaptador = new GuiaAdapter(this::abrirGuia, guia -> cambiarFavorita(guia, tipo));
        listaGuias.setLayoutManager(new LinearLayoutManager(this));
        listaGuias.setHasFixedSize(true);
        listaGuias.setAdapter(adaptador);

        cargarGuias(tipo);
    }

    // Pide las guías del tipo elegido. Si no hay, muestra un aviso; si llegaron, las pone en la lista. Si la
    // sesión venció, manda a iniciar sesión, y si hubo otro error lo muestra.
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

    // Muestra un aviso de agregada o quitada de favoritas, cambia la guía y al terminar vuelve a cargar la
    // lista para que se vea la estrella nueva.
    private void cambiarFavorita(@NonNull Guia guia, int tipo) {
        Toast.makeText(this, guia.isFavorita() ? R.string.guia_quitada_favoritas : R.string.guia_agregada_favoritas,
                Toast.LENGTH_SHORT).show();
        new GuiaRepository(this).cambiarFavorita(guia, () -> {
            if (!isFinishing() && !isDestroyed()) cargarGuias(tipo);
        });
    }

    // Abre la pantalla con el detalle completo de la guía que se tocó, mandándole la guía.
    private void abrirGuia(@NonNull Guia guia) {
        Intent intent = new Intent(this, GuiaDetalleActivity.class);
        intent.putExtra(GuiaDetalleActivity.EXTRA_GUIA, guia);
        startActivity(intent);
    }

    // Esconde la lista y en su lugar muestra un mensaje.
    private void mostrarMensaje(String mensaje) {
        listaGuias.setVisibility(View.GONE);
        txtEstado.setText(mensaje);
        txtEstado.setVisibility(View.VISIBLE);
    }
}
