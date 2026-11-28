package com.hygeonix.AcreditaTech.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de un test de un usuario (tabla eevaluacion del backend).
 * Los tests se presentan en la web; la app solo los lee.
 */
public class Evaluacion {
    public int id_evaluacion;
    public int id_usuario;
    /** 1 = técnica, 2 = salud ocupacional. */
    public int tipo_evaluacion;
    public double calificacion;
    /** "Pendiente", "Aprobado", "No Aprobado" (técnica) o "Apto", "No Apto" (salud). */
    public String estado_aprobacion;
    public int intentos_acumulados;
    /**
     * Temas donde sacó la mitad de los puntos o menos en su último intento.
     * En el backend se calculaban con las respuestas (cpregunta/erespuesta);
     * aquí vienen ya calculados en los datos de prueba. Sirven para las guías de refuerzo.
     */
    public List<String> temas_debiles = new ArrayList<>();

    public Evaluacion(int id_evaluacion, int id_usuario, int tipo_evaluacion,
                      double calificacion, String estado_aprobacion, int intentos_acumulados) {
        this.id_evaluacion = id_evaluacion;
        this.id_usuario = id_usuario;
        this.tipo_evaluacion = tipo_evaluacion;
        this.calificacion = calificacion;
        this.estado_aprobacion = estado_aprobacion;
        this.intentos_acumulados = intentos_acumulados;
    }
}
