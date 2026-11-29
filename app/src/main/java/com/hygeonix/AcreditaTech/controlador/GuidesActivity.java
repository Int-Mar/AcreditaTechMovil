package com.hygeonix.AcreditaTech.controlador;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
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
    private CardView btnFavoritas;
    private ImageView iconoFavoritas;
    private boolean soloFavoritas;
    private View scrollTarjetas;
    private RecyclerView listaBusqueda;
    private TextView txtSinResultados;
    private GuiaAdapter adaptador;
    private GuiaRepository repositorio;

    private final Handler esperaBusqueda = new Handler(Looper.getMainLooper());
    private final Runnable buscarAhora = this::buscar;

    // Al abrir la pantalla de guías, prepara los dos botones que abren las guías técnicas y las de salud.
    // También prepara el buscador para que busque un momento después de que el usuario deja de escribir, la
    // equis para borrar lo escrito y el botón de la estrella para ver solo favoritas.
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

        btnFavoritas = findViewById(R.id.btnFiltroFavoritas);
        iconoFavoritas = findViewById(R.id.imgFiltroFavoritas);
        btnFavoritas.setOnClickListener(v -> {
            soloFavoritas = !soloFavoritas;
            pintarFiltroFavoritas();
            buscar();
        });
        pintarFiltroFavoritas();
    }

    // Cada vez que el usuario regresa a esta pantalla, vuelve a buscar si había texto escrito o el botón de
    // favoritas prendido, para que se vea lo más nuevo.
    @Override
    protected void onResume() {
        super.onResume();
        if (soloFavoritas || !textoBuscado().isEmpty()) buscar();
    }

    // Al cerrar la pantalla, cancela la búsqueda que estaba por hacerse.
    @Override
    protected void onDestroy() {
        esperaBusqueda.removeCallbacks(buscarAhora);
        super.onDestroy();
    }

    // Regresa lo que el usuario escribió en el buscador, sin espacios al inicio ni al final.
    private String textoBuscado() {
        return etBuscar.getText().toString().trim();
    }

    // Muestra u oculta la equis según haya texto. Si no hay texto ni el botón de favoritas prendido, regresa a las
    // tarjetas normales. Si no, busca las guías y muestra los resultados, o un mensaje si no hay ninguno. Si
    // mientras tanto el usuario cambió algo, ignora la respuesta vieja.
    private void buscar() {
        String texto = textoBuscado();
        btnLimpiar.setVisibility(texto.isEmpty() ? View.GONE : View.VISIBLE);
        if (texto.isEmpty() && !soloFavoritas) {
            mostrarTarjetas();
            return;
        }
        boolean favoritas = soloFavoritas;
        repositorio.buscarGuias(texto, favoritas, new GuiaRepository.Respuesta() {
            @Override
            public void alTerminar(@NonNull List<Guia> guias) {
                if (isFinishing() || isDestroyed() || !texto.equals(textoBuscado()) || favoritas != soloFavoritas) return;
                adaptador.submitList(guias);
                txtSinResultados.setText(favoritas && texto.isEmpty() ? R.string.favoritas_vacias : R.string.buscar_sin_resultados);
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

    // Pinta el botón de la estrella: azul con estrella amarilla cuando está prendido y del color de las
    // tarjetas con estrella gris cuando está apagado.
    private void pintarFiltroFavoritas() {
        btnFavoritas.setCardBackgroundColor(soloFavoritas
                ? ContextCompat.getColor(this, R.color.btn_general)
                : obtenerColorTarjeta());
        iconoFavoritas.setImageResource(soloFavoritas ? R.drawable.ic_estrella_llena : R.drawable.ic_estrella_gris);
        btnFavoritas.setContentDescription(getString(soloFavoritas ? R.string.filtro_favoritas_quitar : R.string.filtro_favoritas_ver));
    }

    // Busca el color de las tarjetas del tema actual, claro u oscuro.
    private int obtenerColorTarjeta() {
        TypedValue valor = new TypedValue();
        getTheme().resolveAttribute(R.attr.appCardColor, valor, true);
        return valor.data;
    }

    // Esconde los resultados de búsqueda y vuelve a mostrar las tarjetas de guías técnicas y de salud.
    private void mostrarTarjetas() {
        adaptador.submitList(null);
        listaBusqueda.setVisibility(View.GONE);
        txtSinResultados.setVisibility(View.GONE);
        scrollTarjetas.setVisibility(View.VISIBLE);
    }

    // Muestra un aviso de agregada o quitada de favoritas, cambia la guía y al terminar vuelve a buscar para
    // que se vea la estrella nueva.
    private void cambiarFavorita(@NonNull Guia guia) {
        Toast.makeText(this, guia.isFavorita() ? R.string.guia_quitada_favoritas : R.string.guia_agregada_favoritas,
                Toast.LENGTH_SHORT).show();
        repositorio.cambiarFavorita(guia, () -> {
            if (!isFinishing() && !isDestroyed()) buscar();
        });
    }

    // Abre la pantalla con el detalle completo de la guía que se tocó, mandándole la guía.
    private void abrirGuia(@NonNull Guia guia) {
        Intent intent = new Intent(this, GuiaDetalleActivity.class);
        intent.putExtra(GuiaDetalleActivity.EXTRA_GUIA, guia);
        startActivity(intent);
    }
}
