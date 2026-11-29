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
        void alTerminar(@NonNull List<Guia> guias);

        void alFallar(@NonNull Resultado<?> resultado);
    }

    private static final ExecutorService HILO_FONDO = Executors.newSingleThreadExecutor();

    private final SessionManager sesion;
    private final Handler hiloPrincipal = new Handler(Looper.getMainLooper());

    public GuiaRepository(Context contexto) {
        this.sesion = new SessionManager(contexto);
    }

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

    public void cambiarFavorita(Guia guia, Runnable alTerminar) {
        String token = sesion.getToken();
        boolean nuevaFavorita = !guia.isFavorita();
        HILO_FONDO.execute(() -> {
            GuiaServicio.cambiarFavorita(token, guia.getIdGuia(), nuevaFavorita);
            hiloPrincipal.post(alTerminar);
        });
    }
}
