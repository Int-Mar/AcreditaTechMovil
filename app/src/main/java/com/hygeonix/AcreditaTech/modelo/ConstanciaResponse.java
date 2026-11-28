package com.hygeonix.AcreditaTech.modelo;

/** Lo que regresa ConstanciaServicio.verMiConstancia. */
public class ConstanciaResponse {

    private boolean tieneConstancia;
    /** true si aprobó las dos pruebas y aún no la ha generado. */
    private boolean puedeGenerar;
    private String codigo;
    private String emitida;
    private String vigenteHasta;
    /** "Vigente" o "Vencida". */
    private String estado;

    public ConstanciaResponse() { }

    public boolean isTieneConstancia() { return tieneConstancia; }
    public void setTieneConstancia(boolean tieneConstancia) { this.tieneConstancia = tieneConstancia; }

    public boolean isPuedeGenerar() { return puedeGenerar; }
    public void setPuedeGenerar(boolean puedeGenerar) { this.puedeGenerar = puedeGenerar; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getEmitida() { return emitida; }
    public void setEmitida(String emitida) { this.emitida = emitida; }

    public String getVigenteHasta() { return vigenteHasta; }
    public void setVigenteHasta(String vigenteHasta) { this.vigenteHasta = vigenteHasta; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
