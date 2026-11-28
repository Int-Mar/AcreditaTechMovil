package com.hygeonix.AcreditaTech.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de un test de un usuario (tabla eevaluacion).
 * Los tests se presentan en la web; la app solo los lee.
 */
public class Evaluacion {

    private int idEvaluacion;
    private int idUsuario;
    /** 1 = técnica, 2 = salud ocupacional. */
    private int tipoEvaluacion;
    private double calificacion;
    /** "Pendiente", "Aprobado", "No Aprobado" (técnica) o "Apto", "No Apto" (salud). */
    private String estadoAprobacion;
    private int intentosAcumulados;
    /**
     * Temas donde sacó la mitad de los puntos o menos en su último intento
     * (por ejemplo "E-T2"). Sirven para las guías de refuerzo.
     */
    private List<String> temasDebiles = new ArrayList<>();

    public Evaluacion() { }

    public Evaluacion(int idUsuario, int tipoEvaluacion, double calificacion,
                      String estadoAprobacion, int intentosAcumulados) {
        this.idUsuario = idUsuario;
        this.tipoEvaluacion = tipoEvaluacion;
        this.calificacion = calificacion;
        this.estadoAprobacion = estadoAprobacion;
        this.intentosAcumulados = intentosAcumulados;
    }

    public int getIdEvaluacion() { return idEvaluacion; }
    public void setIdEvaluacion(int idEvaluacion) { this.idEvaluacion = idEvaluacion; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getTipoEvaluacion() { return tipoEvaluacion; }
    public void setTipoEvaluacion(int tipoEvaluacion) { this.tipoEvaluacion = tipoEvaluacion; }

    public double getCalificacion() { return calificacion; }
    public void setCalificacion(double calificacion) { this.calificacion = calificacion; }

    public String getEstadoAprobacion() { return estadoAprobacion; }
    public void setEstadoAprobacion(String estadoAprobacion) { this.estadoAprobacion = estadoAprobacion; }

    public int getIntentosAcumulados() { return intentosAcumulados; }
    public void setIntentosAcumulados(int intentosAcumulados) { this.intentosAcumulados = intentosAcumulados; }

    public List<String> getTemasDebiles() { return temasDebiles; }
    public void setTemasDebiles(List<String> temasDebiles) {
        this.temasDebiles = temasDebiles != null ? temasDebiles : new ArrayList<>();
    }
}
