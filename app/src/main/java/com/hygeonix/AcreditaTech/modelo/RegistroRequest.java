package com.hygeonix.AcreditaTech.modelo;

/**
 * Datos para registrar un usuario. El registro se hace en la web;
 * está aquí para que la regla exista en Java.
 */
public class RegistroRequest {

    private String nombre;
    private String correo;
    private String contrasena;
    private String telefono;
    private String curp;
    private Integer idAlcaldia;
    private Integer idOficio;
    private boolean aceptaTerminos;

    public RegistroRequest() { }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getCurp() { return curp; }
    public void setCurp(String curp) { this.curp = curp; }

    public Integer getIdAlcaldia() { return idAlcaldia; }
    public void setIdAlcaldia(Integer idAlcaldia) { this.idAlcaldia = idAlcaldia; }

    public Integer getIdOficio() { return idOficio; }
    public void setIdOficio(Integer idOficio) { this.idOficio = idOficio; }

    public boolean isAceptaTerminos() { return aceptaTerminos; }
    public void setAceptaTerminos(boolean aceptaTerminos) { this.aceptaTerminos = aceptaTerminos; }
}
