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
import com.hygeonix.AcreditaTech.servicio.AvanceServicio;
import com.hygeonix.AcreditaTech.servicio.PerfilServicio;
import com.hygeonix.AcreditaTech.servicio.Resultado;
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

        // Botón Test Técnico
        btnTecnico.setOnClickListener(v -> abrirResultado("TECNICO"));
        // Botón Test Ocupacional
        btnOcupacional.setOnClickListener(v -> abrirResultado("OCUPACIONAL"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        mostrarOficio();
        cargarAvance();
    }

    /**
     * El título muestra el oficio con el que se registró (Plomería, Carpintería...).
     * Se guarda al iniciar sesión; si no está, se pide a PerfilServicio.
     */
    private void mostrarOficio() {
        String oficio = sesion.getOficio();
        if (oficio.trim().isEmpty()) {
            Resultado<PerfilResponse> perfil = PerfilServicio.verPerfil(sesion.getToken());
            if (perfil.esExito() && perfil.datos != null && perfil.datos.perfil != null
                    && perfil.datos.perfil.nombre_oficio != null) {
                oficio = perfil.datos.perfil.nombre_oficio;
                sesion.guardarOficio(oficio);
            }
        }
        if (oficio.trim().isEmpty()) txtTitulo.setText(R.string.user_panel_title);
        else txtTitulo.setText(oficio);
    }

    private void abrirResultado(String tipo) {
        Intent intent = new Intent(MenuActivity.this, TestResultActivity.class);
        intent.putExtra("TIPO_TEST", tipo);
        startActivity(intent);
    }

    private void cargarAvance() {
        Resultado<AvanceResponse> resultado = AvanceServicio.verAvance(sesion.getToken());
        if (Pantalla.sesionExpirada(this, resultado)) return;
        if (!resultado.esExito() || resultado.datos == null) {
            txtPorcentaje.setText(Pantalla.mensaje(this, resultado, R.string.error_interno));
            return;
        }
        mostrarAvance(resultado.datos);
    }

    private void mostrarAvance(AvanceResponse avance) {
        txtPorcentaje.setText(getString(R.string.avance_porcentaje, avance.porcentaje));
        progressAvance.setProgress(avance.porcentaje);
        txtEstatus.setText(avance.estatus != null ? avance.estatus : "");

        boolean tecnicaAprobada = avance.tecnica != null && avance.tecnica.aprobada;
        boolean saludAprobada = avance.salud != null && avance.salud.aprobada;
        txtTecnica.setText(getString(R.string.avance_tecnica,
                tecnicaAprobada ? getString(R.string.estado_aprobada) : estado(avance.tecnica)));
        txtSalud.setText(getString(R.string.avance_salud,
                saludAprobada ? getString(R.string.estado_apta) : estado(avance.salud)));
    }

    /** El estado lo manda el servicio; si no viene, "Pendiente". */
    private String estado(AvanceResponse.Prueba prueba) {
        return prueba != null && prueba.estado != null
                ? prueba.estado : getString(R.string.estado_pendiente);
    }
}
