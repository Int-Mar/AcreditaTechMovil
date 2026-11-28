package com.hygeonix.AcreditaTech.modelo;

/**
 * Lo que hace falta para dibujar el PDF de la Pre-Constancia
 * (en el backend: obtenerDatosTrabajador + la constancia).
 */
public class DatosConstancia {
    public final Usuario trabajador;
    public final PreConstancia constancia;
    public final int meses_vigencia;

    public DatosConstancia(Usuario trabajador, PreConstancia constancia, int meses_vigencia) {
        this.trabajador = trabajador;
        this.constancia = constancia;
        this.meses_vigencia = meses_vigencia;
    }
}
