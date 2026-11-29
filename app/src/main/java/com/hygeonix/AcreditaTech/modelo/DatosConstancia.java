package com.hygeonix.AcreditaTech.modelo;

public class DatosConstancia {

    private Usuario trabajador;
    private PreConstancia constancia;
    private int mesesVigencia;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public DatosConstancia() { }

    // Junta todo lo que se necesita para hacer el PDF: los datos del trabajador, su constancia y cuántos
    // meses dura.
    public DatosConstancia(Usuario trabajador, PreConstancia constancia, int mesesVigencia) {
        this.trabajador = trabajador;
        this.constancia = constancia;
        this.mesesVigencia = mesesVigencia;
    }

    // Regresa y cambia los datos del trabajador.
    public Usuario getTrabajador() { return trabajador; }
    public void setTrabajador(Usuario trabajador) { this.trabajador = trabajador; }

    // Regresa y cambia la constancia.
    public PreConstancia getConstancia() { return constancia; }
    public void setConstancia(PreConstancia constancia) { this.constancia = constancia; }

    // Regresa y cambia cuántos meses dura la constancia.
    public int getMesesVigencia() { return mesesVigencia; }
    public void setMesesVigencia(int mesesVigencia) { this.mesesVigencia = mesesVigencia; }
}
