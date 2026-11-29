package com.hygeonix.AcreditaTech.util;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.modelo.GuiasResponse;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GuiaRepository {

    public interface Respuesta {
        // Se llama cuando las guías llegaron bien, con la lista de guías.
        void alTerminar(@NonNull List<Guia> guias);

        // Se llama cuando algo salió mal, con el resultado que explica el error.
        void alFallar(@NonNull Resultado<?> resultado);
    }

    private static final ExecutorService HILO_FONDO = Executors.newSingleThreadExecutor();

    private final SessionManager sesion;
    private final Handler hiloPrincipal = new Handler(Looper.getMainLooper());

    // Prepara el acceso a la sesión guardada para poder pedir las guías.
    public GuiaRepository(Context contexto) {
        this.sesion = new SessionManager(contexto);
    }

    // Pide las guías del tipo indicado en segundo plano para no trabar la pantalla, y cuando termina avisa a
    // la pantalla si llegaron bien o si hubo un error.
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

    // Busca guías por título en segundo plano, con la opción de solo favoritas, y cuando termina avisa a la
    // pantalla con los resultados o con el error.
    public void buscarGuias(String texto, boolean soloFavoritas, Respuesta respuesta) {
        String token = sesion.getToken();
        HILO_FONDO.execute(() -> {
            Resultado<GuiasResponse> resultado = GuiaServicio.buscarGuias(token, texto, soloFavoritas);
            hiloPrincipal.post(() -> {
                if (resultado.esExito() && resultado.datos != null) {
                    respuesta.alTerminar(resultado.datos.getGuias());
                } else {
                    respuesta.alFallar(resultado);
                }
            });
        });
    }

    // Marca la guía como favorita si no lo era, o se la quita si ya lo era. Lo hace en segundo plano y al
    // terminar avisa a la pantalla.
    public void cambiarFavorita(Guia guia, Runnable alTerminar) {
        String token = sesion.getToken();
        boolean nuevaFavorita = !guia.isFavorita();
        HILO_FONDO.execute(() -> {
            GuiaServicio.cambiarFavorita(token, guia.getIdGuia(), nuevaFavorita);
            hiloPrincipal.post(alTerminar);
        });
    }
}
