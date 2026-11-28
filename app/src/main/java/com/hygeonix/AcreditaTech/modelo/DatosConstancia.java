package com.hygeonix.AcreditaTech.modelo;

/** Lo que hace falta para dibujar el PDF de la Pre-Constancia. */
public class DatosConstancia {

    private Usuario trabajador;
    private PreConstancia constancia;
    private int mesesVigencia;

    public DatosConstancia() { }

    public DatosConstancia(Usuario trabajador, PreConstancia constancia, int mesesVigencia) {
        this.trabajador = trabajador;
        this.constancia = constancia;
        this.mesesVigencia = mesesVigencia;
    }

    public Usuario getTrabajador() { return trabajador; }
    public void setTrabajador(Usuario trabajador) { this.trabajador = trabajador; }

    public PreConstancia getConstancia() { return constancia; }
    public void setConstancia(PreConstancia constancia) { this.constancia = constancia; }

    public int getMesesVigencia() { return mesesVigencia; }
    public void setMesesVigencia(int mesesVigencia) { this.mesesVigencia = mesesVigencia; }
}
