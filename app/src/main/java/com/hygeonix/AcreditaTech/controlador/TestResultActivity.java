package com.hygeonix.AcreditaTech.controlador;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.AvanceResponse;
import com.hygeonix.AcreditaTech.util.AvanceServicio;
import com.hygeonix.AcreditaTech.util.Resultado;
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.util.SessionManager;

public class TestResultActivity extends AppCompatActivity {

    public static final String EXTRA_AVANCE = "com.hygeonix.AcreditaTech.EXTRA_AVANCE";
    public static final String EXTRA_TIPO_TEST = "com.hygeonix.AcreditaTech.EXTRA_TIPO_TEST";

    public static final int TIPO_GENERAL = 0;
    public static final int TIPO_TECNICO = 1;
    public static final int TIPO_OCUPACIONAL = 2;

    private int tipoTest;
    private TextView txtTitulo;
    private TextView txtPorcentaje;
    private TextView txtDetalle;
    private TextView txtFeedbackTitulo;
    private TextView txtFeedbackMensaje;
    private View cajaPuntaje;

    // Al abrir la pantalla de resultados, revisa de qué prueba se trata y pone el título que toca. Mientras
    // tanto muestra que está cargando. Si le mandaron el avance, lo muestra de una vez; si no, lo pide.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_result);

        NavActivity.setupNav(this);

        tipoTest = getIntent().getIntExtra(EXTRA_TIPO_TEST, TIPO_GENERAL);

        txtTitulo = findViewById(R.id.txtTestTitle);
        txtPorcentaje = findViewById(R.id.txtPercentage);
        txtDetalle = findViewById(R.id.txtAcerts);
        txtFeedbackTitulo = findViewById(R.id.txtFeedbackTitle);
        txtFeedbackMensaje = findViewById(R.id.txtFeedbackMessage);
        cajaPuntaje = findViewById(R.id.layoutScoreBox);

        switch (tipoTest) {
            case TIPO_TECNICO:
                txtTitulo.setText(R.string.result_titulo_tecnico);
                break;
            case TIPO_OCUPACIONAL:
                txtTitulo.setText(R.string.result_titulo_ocupacional);
                break;
            default:
                txtTitulo.setText(R.string.result_titulo_general);
                break;
        }
        txtPorcentaje.setText(R.string.result_cargando);
        txtDetalle.setText(R.string.cargando);
        txtFeedbackTitulo.setText("");
        txtFeedbackMensaje.setText("");

        AvanceResponse avance = IntentCompat.getParcelableExtra(getIntent(), EXTRA_AVANCE, AvanceResponse.class);
        if (avance != null) {
            mostrar(avance);
        } else {
            cargar();
        }
    }

    // Pide el avance del usuario. Si la sesión venció, lo manda a iniciar sesión; si hubo un error, lo
    // muestra; si salió bien, lo enseña.
    private void cargar() {
        Resultado<AvanceResponse> resultado =
                AvanceServicio.verAvance(new SessionManager(this).getToken());
        if (Pantalla.sesionExpirada(this, resultado)) return;
        if (!resultado.esExito() || resultado.datos == null) {
            txtDetalle.setText(Pantalla.mensaje(this, resultado, R.string.error_interno));
            return;
        }
        mostrar(resultado.datos);
    }

    // Llena la pantalla según la prueba. En la técnica muestra los puntos, el estado y los intentos. En la de
    // salud muestra si está apto y los intentos. En la general muestra el porcentaje y qué le falta. En todos
    // los casos pone el mensaje y el color que corresponden.
    private void mostrar(AvanceResponse avance) {
        AvanceResponse.Prueba tecnica = avance.getTecnica();
        AvanceResponse.Prueba salud = avance.getSalud();

        switch (tipoTest) {
            case TIPO_TECNICO: {
                double puntos = tecnica.getCalificacion() != null ? tecnica.getCalificacion() : 0;
                txtPorcentaje.setText(getString(R.string.result_puntos, puntos));
                txtDetalle.setText(getString(R.string.result_estado_intentos,
                        tecnica.isAprobada() ? getString(R.string.estado_aprobada) : textoEstado(tecnica),
                        tecnica.getIntentos()));
                retroalimentacion(tecnica.isAprobada(), pendiente(tecnica),
                        getString(R.string.result_tecnica_bien),
                        getString(R.string.result_tecnica_mal));
                break;
            }
            case TIPO_OCUPACIONAL:
                txtPorcentaje.setText(salud.isAprobada() ? getString(R.string.estado_apta) : textoEstado(salud));
                txtDetalle.setText(getString(R.string.result_intentos, salud.getIntentos()));
                retroalimentacion(salud.isAprobada(), pendiente(salud),
                        getString(R.string.result_salud_bien),
                        getString(R.string.result_salud_mal));
                break;
            default:
                txtPorcentaje.setText(getString(R.string.result_porcentaje, avance.getPorcentaje()));
                txtDetalle.setText(avance.getEstatus() != null ? avance.getEstatus() : "");
                retroalimentacion(avance.getPorcentaje() == 100, avance.getPorcentaje() == 0
                                && pendiente(tecnica) && pendiente(salud),
                        getString(R.string.result_general_bien),
                        getString(R.string.result_general_falta, getString(
                                tecnica.isAprobada() ? R.string.result_falta_salud
                                        : salud.isAprobada() ? R.string.result_falta_tecnica
                                        : R.string.result_falta_ambas)));
                break;
        }
    }

    // Pinta el recuadro del resultado y pone su mensaje: amarillo si todavía no hace la prueba, verde si la
    // aprobó y rojo si no la aprobó.
    private void retroalimentacion(boolean aprobada, boolean sinHacer,
                                   String mensajeBien, String mensajeMal) {
        if (sinHacer) {
            cajaPuntaje.setBackgroundResource(R.drawable.bg_score_yellow);
            txtFeedbackTitulo.setText(R.string.feedback_sin_hacer_titulo);
            txtFeedbackMensaje.setText(R.string.feedback_sin_hacer_mensaje);
        } else if (aprobada) {
            cajaPuntaje.setBackgroundResource(R.drawable.bg_score_green);
            txtFeedbackTitulo.setText(R.string.feedback_aprobado_titulo);
            txtFeedbackMensaje.setText(mensajeBien);
        } else {
            cajaPuntaje.setBackgroundResource(R.drawable.bg_score_red);
            txtFeedbackTitulo.setText(R.string.feedback_reprobado_titulo);
            txtFeedbackMensaje.setText(mensajeMal);
        }
    }

    // Dice si una prueba todavía no se ha hecho.
    private static boolean pendiente(AvanceResponse.Prueba p) {
        return p.getEstado() == null || "Pendiente".equals(p.getEstado());
    }

    // Regresa el estado de una prueba; si no tiene, regresa la palabra pendiente.
    private String textoEstado(AvanceResponse.Prueba p) {
        return p.getEstado() != null ? p.getEstado() : getString(R.string.estado_pendiente);
    }
}
