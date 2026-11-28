package com.hygeonix.AcreditaTech.modelo;

/** Una Pre-Constancia emitida (tabla mpre_constancia del backend). */
public class PreConstancia {
    public int id_constancia;
    public int id_evaluacion;
    public int id_usuario;
    /** Folio, por ejemplo "ACR-1A2B3C4D". */
    public String codigo;
    /** Fechas en formato "aaaa-mm-dd". */
    public String fecha_emision;
    public String fecha_vencimiento;
    /** Firma HMAC-SHA256 de "codigo|id_usuario|fecha". */
    public String firma_digital;
}
