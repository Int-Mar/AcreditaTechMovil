package com.hygeonix.AcreditaTech.modelo;

public class RegistroRequest {

    private String nombre;
    private String correo;
    private String contrasena;
    private String telefono;
    private String curp;
    private Integer idAlcaldia;
    private Integer idOficio;
    private boolean aceptaTerminos;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public RegistroRequest() { }

    // Regresa y cambia el nombre.
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    // Regresa y cambia el correo.
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    // Regresa y cambia la contraseña.
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    // Regresa y cambia el teléfono.
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    // Regresa y cambia la CURP.
    public String getCurp() { return curp; }
    public void setCurp(String curp) { this.curp = curp; }

    // Regresa y cambia la alcaldía elegida.
    public Integer getIdAlcaldia() { return idAlcaldia; }
    public void setIdAlcaldia(Integer idAlcaldia) { this.idAlcaldia = idAlcaldia; }

    // Regresa y cambia el oficio elegido.
    public Integer getIdOficio() { return idOficio; }
    public void setIdOficio(Integer idOficio) { this.idOficio = idOficio; }

    // Dice y cambia si aceptó los términos y condiciones.
    public boolean isAceptaTerminos() { return aceptaTerminos; }
    public void setAceptaTerminos(boolean aceptaTerminos) { this.aceptaTerminos = aceptaTerminos; }
}
