package com.hygeonix.AcreditaTech.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.modelo.GuiasResponse;
import com.hygeonix.AcreditaTech.servicio.GuiaServicio;
import com.hygeonix.AcreditaTech.servicio.Resultado;
import com.hygeonix.AcreditaTech.util.SessionManager;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Trae las guías del oficio del trabajador desde GuiaServicio (que lee SQLite).
 *
 * La consulta corre en un hilo aparte para no trabar la pantalla, y la
 * respuesta regresa al hilo principal para poder tocar las vistas.
 */
public class GuiaRepository {

    public interface Respuesta {
        void alTerminar(@NonNull List<Guia> guias);

        /** El servicio respondió con un error (400, 401, 404...). */
        void alFallar(@NonNull Resultado<?> resultado);
    }

    /** Un solo hilo para todas las consultas de guías. */
    private static final ExecutorService HILO_FONDO = Executors.newSingleThreadExecutor();

    private final SessionManager sesion;
    private final Handler hiloPrincipal = new Handler(Looper.getMainLooper());

    public GuiaRepository(Context contexto) {
        this.sesion = new SessionManager(contexto);
    }

    /** @param tipo 1 = técnica, 2 = salud ocupacional, null = todas. */
    public void obtenerGuias(Integer tipo, Respuesta respuesta) {
        String token = sesion.getToken();
        HILO_FONDO.execute(() -> {
            Resultado<GuiasResponse> resultado = GuiaServicio.verGuias(token, tipo, false);
            hiloPrincipal.post(() -> {
                if (resultado.esExito() && resultado.datos != null) {
                    respuesta.alTerminar(resultado.datos.getGuias());
                } else {
                    respuesta.alFallar(resultado);
                }
            });
        });
    }
}
