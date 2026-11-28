package com.hygeonix.AcreditaTech.modelo;

/**
 * Datos para registrar un usuario (POST /api/acceso/registro en el backend).
 * El registro se hace en la web; está aquí para que la regla exista en Java.
 */
public class RegistroRequest {
    public String nombre;
    public String correo;
    public String contrasena;
    public String telefono;
    public String curp;
    public Integer id_alcaldia;
    public Integer id_oficio;
    public boolean acepta_terminos;
}
