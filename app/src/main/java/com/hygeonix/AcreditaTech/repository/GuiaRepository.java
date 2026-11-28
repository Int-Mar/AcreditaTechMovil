package com.hygeonix.AcreditaTech.repository;

import android.content.Context;

import androidx.annotation.NonNull;

import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.modelo.GuiasResponse;
import com.hygeonix.AcreditaTech.servicio.GuiaServicio;
import com.hygeonix.AcreditaTech.servicio.Resultado;
import com.hygeonix.AcreditaTech.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Trae las guías del oficio del trabajador desde GuiaServicio (antes GET /api/guias).
 * El servicio ya filtra por el oficio del usuario de la sesión.
 *
 * No se guarda ninguna copia en el teléfono.
 */
public class GuiaRepository {

    public interface Respuesta {
        void alTerminar(@NonNull List<Guia> guias);

        /** El servicio respondió con un error (400, 401, 404...). */
        void alFallar(@NonNull Resultado<?> resultado);
    }

    private final SessionManager sesion;

    public GuiaRepository(Context contexto) {
        this.sesion = new SessionManager(contexto);
    }

    /** @param tipo 1 = técnica, 2 = salud ocupacional, null = todas. */
    public void obtenerGuias(Integer tipo, Respuesta respuesta) {
        Resultado<GuiasResponse> resultado = GuiaServicio.verGuias(sesion.getToken(), tipo, false);
        if (resultado.esExito() && resultado.datos != null) {
            List<Guia> guias = resultado.datos.guias != null ? resultado.datos.guias : new ArrayList<>();
            respuesta.alTerminar(guias);
        } else {
            respuesta.alFallar(resultado);
        }
    }
}
