package com.hygeonix.AcreditaTech.modelo;

import java.util.ArrayList;
import java.util.List;

public class Evaluacion {

    private int idEvaluacion;
    private int idUsuario;
    private int tipoEvaluacion;
    private double calificacion;
    private String estadoAprobacion;
    private int intentosAcumulados;
    private List<String> temasDebiles = new ArrayList<>();

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public Evaluacion() { }

    // Crea una evaluación con el usuario, el tipo de prueba, la calificación, el estado y los intentos.
    public Evaluacion(int idUsuario, int tipoEvaluacion, double calificacion,
                      String estadoAprobacion, int intentosAcumulados) {
        this.idUsuario = idUsuario;
        this.tipoEvaluacion = tipoEvaluacion;
        this.calificacion = calificacion;
        this.estadoAprobacion = estadoAprobacion;
        this.intentosAcumulados = intentosAcumulados;
    }

    // Regresa y cambia el número de la evaluación.
    public int getIdEvaluacion() { return idEvaluacion; }
    public void setIdEvaluacion(int idEvaluacion) { this.idEvaluacion = idEvaluacion; }

    // Regresa y cambia el número del usuario que la hizo.
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    // Dice y cambia si es la prueba técnica o la de salud.
    public int getTipoEvaluacion() { return tipoEvaluacion; }
    public void setTipoEvaluacion(int tipoEvaluacion) { this.tipoEvaluacion = tipoEvaluacion; }

    // Regresa y cambia la calificación.
    public double getCalificacion() { return calificacion; }
    public void setCalificacion(double calificacion) { this.calificacion = calificacion; }

    // Regresa y cambia el estado de la evaluación, por ejemplo aprobado o pendiente.
    public String getEstadoAprobacion() { return estadoAprobacion; }
    public void setEstadoAprobacion(String estadoAprobacion) { this.estadoAprobacion = estadoAprobacion; }

    // Regresa y cambia cuántos intentos lleva.
    public int getIntentosAcumulados() { return intentosAcumulados; }
    public void setIntentosAcumulados(int intentosAcumulados) { this.intentosAcumulados = intentosAcumulados; }

    // Regresa y cambia los temas donde le fue mal; si llega vacío, pone una lista vacía.
    public List<String> getTemasDebiles() { return temasDebiles; }
    public void setTemasDebiles(List<String> temasDebiles) {
        this.temasDebiles = temasDebiles != null ? temasDebiles : new ArrayList<>();
    }
}
