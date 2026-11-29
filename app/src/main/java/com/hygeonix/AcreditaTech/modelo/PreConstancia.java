package com.hygeonix.AcreditaTech.modelo;

public class PreConstancia {

    private int idConstancia;
    private int idEvaluacion;
    private int idUsuario;
    private String codigo;
    private String fechaEmision;
    private String fechaVencimiento;
    private String firmaDigital;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public PreConstancia() { }

    // Crea una constancia con la evaluación, el usuario, el código, la fecha en que se hizo, la fecha en que
    // vence y su firma.
    public PreConstancia(int idEvaluacion, int idUsuario, String codigo, String fechaEmision,
                         String fechaVencimiento, String firmaDigital) {
        this.idEvaluacion = idEvaluacion;
        this.idUsuario = idUsuario;
        this.codigo = codigo;
        this.fechaEmision = fechaEmision;
        this.fechaVencimiento = fechaVencimiento;
        this.firmaDigital = firmaDigital;
    }

    // Regresa y cambia el número de la constancia.
    public int getIdConstancia() { return idConstancia; }
    public void setIdConstancia(int idConstancia) { this.idConstancia = idConstancia; }

    // Regresa y cambia la evaluación con la que se ganó.
    public int getIdEvaluacion() { return idEvaluacion; }
    public void setIdEvaluacion(int idEvaluacion) { this.idEvaluacion = idEvaluacion; }

    // Regresa y cambia el número del usuario.
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    // Regresa y cambia el código de la constancia.
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    // Regresa y cambia la fecha en que se hizo.
    public String getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(String fechaEmision) { this.fechaEmision = fechaEmision; }

    // Regresa y cambia la fecha en que vence.
    public String getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    // Regresa y cambia la firma que prueba que es auténtica.
    public String getFirmaDigital() { return firmaDigital; }
    public void setFirmaDigital(String firmaDigital) { this.firmaDigital = firmaDigital; }
}
