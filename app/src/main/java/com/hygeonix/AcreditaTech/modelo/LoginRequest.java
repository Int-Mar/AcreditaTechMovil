package com.hygeonix.AcreditaTech.modelo;

public class LoginRequest {

    private String correo;
    private String contrasena;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public LoginRequest() { }

    // Junta el correo y la contraseña que escribió el usuario para iniciar sesión.
    public LoginRequest(String correo, String contrasena) {
        this.correo = correo;
        this.contrasena = contrasena;
    }

    // Regresa y cambia el correo.
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    // Regresa y cambia la contraseña.
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
}
