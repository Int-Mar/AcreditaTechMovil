package com.hygeonix.AcreditaTech.modelo;

/** Una Pre-Constancia emitida (tabla mpre_constancia). */
public class PreConstancia {

    private int idConstancia;
    private int idEvaluacion;
    private int idUsuario;
    /** Folio, por ejemplo "ACR-1A2B3C4D". */
    private String codigo;
    /** Fechas en formato "aaaa-mm-dd". */
    private String fechaEmision;
    private String fechaVencimiento;
    /** Firma HMAC-SHA256 de "codigo|idUsuario|fecha". */
    private String firmaDigital;

    public PreConstancia() { }

    public PreConstancia(int idEvaluacion, int idUsuario, String codigo, String fechaEmision,
                         String fechaVencimiento, String firmaDigital) {
        this.idEvaluacion = idEvaluacion;
        this.idUsuario = idUsuario;
        this.codigo = codigo;
        this.fechaEmision = fechaEmision;
        this.fechaVencimiento = fechaVencimiento;
        this.firmaDigital = firmaDigital;
    }

    public int getIdConstancia() { return idConstancia; }
    public void setIdConstancia(int idConstancia) { this.idConstancia = idConstancia; }

    public int getIdEvaluacion() { return idEvaluacion; }
    public void setIdEvaluacion(int idEvaluacion) { this.idEvaluacion = idEvaluacion; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(String fechaEmision) { this.fechaEmision = fechaEmision; }

    public String getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public String getFirmaDigital() { return firmaDigital; }
    public void setFirmaDigital(String firmaDigital) { this.firmaDigital = firmaDigital; }
}
