package com.hygeonix.AcreditaTech.controlador;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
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
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.util.Reglas;
import com.hygeonix.AcreditaTech.util.Resultado;

import java.util.List;

public class GuidesActivity extends AppCompatActivity {

    private static final long ESPERA_BUSQUEDA_MS = 300;

    private EditText etBuscar;
    private ImageButton btnLimpiar;
    private View scrollTarjetas;
    private RecyclerView listaBusqueda;
    private TextView txtSinResultados;
    private GuiaAdapter adaptador;
    private GuiaRepository repositorio;

    private final Handler esperaBusqueda = new Handler(Looper.getMainLooper());
    private final Runnable buscarAhora = this::buscar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_guias);

        NavActivity.setupNav(this);

        repositorio = new GuiaRepository(this);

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

        etBuscar = findViewById(R.id.etBuscarGuia);
        btnLimpiar = findViewById(R.id.btnLimpiarBusqueda);
        scrollTarjetas = findViewById(R.id.scrollTarjetas);
        listaBusqueda = findViewById(R.id.recyclerBusqueda);
        txtSinResultados = findViewById(R.id.txtBusquedaVacia);

        adaptador = new GuiaAdapter(this::abrirGuia, this::cambiarFavorita);
        listaBusqueda.setLayoutManager(new LinearLayoutManager(this));
        listaBusqueda.setAdapter(adaptador);

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void afterTextChanged(Editable s) {
                esperaBusqueda.removeCallbacks(buscarAhora);
                esperaBusqueda.postDelayed(buscarAhora, ESPERA_BUSQUEDA_MS);
            }
        });
        btnLimpiar.setOnClickListener(v -> etBuscar.setText(""));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!textoBuscado().isEmpty()) buscar();
    }

    @Override
    protected void onDestroy() {
        esperaBusqueda.removeCallbacks(buscarAhora);
        super.onDestroy();
    }

    private String textoBuscado() {
        return etBuscar.getText().toString().trim();
    }

    private void buscar() {
        String texto = textoBuscado();
        btnLimpiar.setVisibility(texto.isEmpty() ? View.GONE : View.VISIBLE);
        if (texto.isEmpty()) {
            mostrarTarjetas();
            return;
        }
        repositorio.buscarGuias(texto, new GuiaRepository.Respuesta() {
            @Override
            public void alTerminar(@NonNull List<Guia> guias) {
                if (isFinishing() || isDestroyed() || !texto.equals(textoBuscado())) return;
                adaptador.submitList(guias);
                scrollTarjetas.setVisibility(View.GONE);
                listaBusqueda.setVisibility(guias.isEmpty() ? View.GONE : View.VISIBLE);
                txtSinResultados.setVisibility(guias.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void alFallar(@NonNull Resultado<?> resultado) {
                if (isFinishing() || isDestroyed()) return;
                if (Pantalla.sesionExpirada(GuidesActivity.this, resultado)) return;
                Toast.makeText(GuidesActivity.this,
                        Pantalla.mensaje(GuidesActivity.this, resultado, R.string.error_interno),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarTarjetas() {
        adaptador.submitList(null);
        listaBusqueda.setVisibility(View.GONE);
        txtSinResultados.setVisibility(View.GONE);
        scrollTarjetas.setVisibility(View.VISIBLE);
    }

    private void cambiarFavorita(@NonNull Guia guia) {
        Toast.makeText(this, guia.isFavorita() ? R.string.guia_quitada_favoritas : R.string.guia_agregada_favoritas,
                Toast.LENGTH_SHORT).show();
        repositorio.cambiarFavorita(guia, () -> {
            if (!isFinishing() && !isDestroyed()) buscar();
        });
    }

    private void abrirGuia(@NonNull Guia guia) {
        Intent intent = new Intent(this, GuiaDetalleActivity.class);
        intent.putExtra(GuiaDetalleActivity.EXTRA_GUIA, guia);
        startActivity(intent);
    }
}
