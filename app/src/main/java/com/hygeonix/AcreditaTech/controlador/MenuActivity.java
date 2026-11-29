package com.hygeonix.AcreditaTech.controlador;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.AvanceResponse;
import com.hygeonix.AcreditaTech.modelo.PerfilResponse;
import com.hygeonix.AcreditaTech.util.AvanceServicio;
import com.hygeonix.AcreditaTech.util.PerfilServicio;
import com.hygeonix.AcreditaTech.util.Resultado;
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.util.SessionManager;

public class MenuActivity extends AppCompatActivity {

    private TextView txtTitulo;
    private TextView txtPorcentaje;
    private TextView txtEstatus;
    private TextView txtTecnica;
    private TextView txtSalud;
    private ProgressBar progressAvance;
    private SessionManager sesion;
    private AvanceResponse avance;

    // Al abrir el menú principal, pone el diseño y el menú de abajo y busca los textos del avance. Los dos
    // botones abren el resultado de la prueba técnica o el de la de salud.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        NavActivity.setupNav(this);
        sesion = new SessionManager(this);

        txtTitulo = findViewById(R.id.txtPanelTitulo);
        txtPorcentaje = findViewById(R.id.txtAvancePorcentaje);
        txtEstatus = findViewById(R.id.txtAvanceEstatus);
        txtTecnica = findViewById(R.id.txtEstadoTecnica);
        txtSalud = findViewById(R.id.txtEstadoSalud);
        progressAvance = findViewById(R.id.progressAvance);

        Button btnTecnico = findViewById(R.id.btnVisualizarTecnico);
        Button btnOcupacional = findViewById(R.id.btnVisualizarOcupacional);

        btnTecnico.setOnClickListener(v -> abrirResultado(TestResultActivity.TIPO_TECNICO));
        btnOcupacional.setOnClickListener(v -> abrirResultado(TestResultActivity.TIPO_OCUPACIONAL));
    }

    // Cada vez que el usuario regresa a esta pantalla, vuelve a mostrar su oficio y su avance actualizado.
    @Override
    protected void onResume() {
        super.onResume();
        mostrarOficio();
        cargarAvance();
    }

    // Pone el oficio del usuario como título. Si no estaba guardado, lo busca en su perfil y lo guarda; si de
    // plano no hay, pone un título general.
    private void mostrarOficio() {
        String oficio = sesion.getOficio();
        if (oficio.trim().isEmpty()) {
            Resultado<PerfilResponse> perfil = PerfilServicio.verPerfil(sesion.getToken());
            if (perfil.esExito() && perfil.datos != null && perfil.datos.getPerfil() != null
                    && perfil.datos.getPerfil().getNombreOficio() != null) {
                oficio = perfil.datos.getPerfil().getNombreOficio();
                sesion.guardarOficio(oficio);
            }
        }
        if (oficio.trim().isEmpty()) txtTitulo.setText(R.string.user_panel_title);
        else txtTitulo.setText(oficio);
    }

    // Abre la pantalla de resultados de la prueba elegida, mandándole el avance del usuario. Si el avance
    // todavía no carga, no hace nada.
    private void abrirResultado(int tipo) {
        if (avance == null) return;
        Intent intent = new Intent(MenuActivity.this, TestResultActivity.class);
        intent.putExtra(TestResultActivity.EXTRA_AVANCE, avance);
        intent.putExtra(TestResultActivity.EXTRA_TIPO_TEST, tipo);
        startActivity(intent);
    }

    // Pide el avance del usuario. Si la sesión venció, lo manda a iniciar sesión; si hubo un error, lo
    // muestra; si salió bien, lo enseña en pantalla.
    private void cargarAvance() {
        Resultado<AvanceResponse> resultado = AvanceServicio.verAvance(sesion.getToken());
        if (Pantalla.sesionExpirada(this, resultado)) return;
        if (!resultado.esExito() || resultado.datos == null) {
            txtPorcentaje.setText(Pantalla.mensaje(this, resultado, R.string.error_interno));
            return;
        }
        avance = resultado.datos;
        mostrarAvance(avance);
    }

    // Muestra el porcentaje de avance, llena la barra, escribe el estatus y dice cómo va en la prueba técnica
    // y en la de salud.
    private void mostrarAvance(AvanceResponse avance) {
        txtPorcentaje.setText(getString(R.string.avance_porcentaje, avance.getPorcentaje()));
        progressAvance.setProgress(avance.getPorcentaje());
        txtEstatus.setText(avance.getEstatus() != null ? avance.getEstatus() : "");

        boolean tecnicaAprobada = avance.getTecnica().isAprobada();
        boolean saludAprobada = avance.getSalud().isAprobada();
        txtTecnica.setText(getString(R.string.avance_tecnica,
                tecnicaAprobada ? getString(R.string.estado_aprobada) : estado(avance.getTecnica())));
        txtSalud.setText(getString(R.string.avance_salud,
                saludAprobada ? getString(R.string.estado_apta) : estado(avance.getSalud())));
    }

    // Regresa el estado de una prueba; si no tiene, regresa la palabra pendiente.
    private String estado(AvanceResponse.Prueba prueba) {
        return prueba != null && prueba.getEstado() != null
                ? prueba.getEstado() : getString(R.string.estado_pendiente);
    }
}
