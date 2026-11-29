package com.hygeonix.AcreditaTech.modelo;

public class LoginResponse {

    private String token;
    private int idTipoUsuario;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public LoginResponse() { }

    // Junta la llave de sesión y el tipo de usuario que regresa el inicio de sesión.
    public LoginResponse(String token, int idTipoUsuario) {
        this.token = token;
        this.idTipoUsuario = idTipoUsuario;
    }

    // Regresa y cambia la llave de sesión.
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    // Regresa y cambia el tipo de usuario, trabajador o administrador.
    public int getIdTipoUsuario() { return idTipoUsuario; }
    public void setIdTipoUsuario(int idTipoUsuario) { this.idTipoUsuario = idTipoUsuario; }
}
