package com.hygeonix.AcreditaTech.modelo;

public class ConstanciaResponse {

    private boolean tieneConstancia;
    private boolean puedeGenerar;
    private String codigo;
    private String emitida;
    private String vigenteHasta;
    private String estado;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public ConstanciaResponse() { }

    // Dice y cambia si el usuario ya tiene constancia.
    public boolean isTieneConstancia() { return tieneConstancia; }
    public void setTieneConstancia(boolean tieneConstancia) { this.tieneConstancia = tieneConstancia; }

    // Dice y cambia si el usuario ya puede generar su constancia.
    public boolean isPuedeGenerar() { return puedeGenerar; }
    public void setPuedeGenerar(boolean puedeGenerar) { this.puedeGenerar = puedeGenerar; }

    // Regresa y cambia el código de la constancia.
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    // Regresa y cambia la fecha en que se hizo la constancia.
    public String getEmitida() { return emitida; }
    public void setEmitida(String emitida) { this.emitida = emitida; }

    // Regresa y cambia la fecha hasta la que sirve la constancia.
    public String getVigenteHasta() { return vigenteHasta; }
    public void setVigenteHasta(String vigenteHasta) { this.vigenteHasta = vigenteHasta; }

    // Dice y cambia si la constancia está vigente o vencida.
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
