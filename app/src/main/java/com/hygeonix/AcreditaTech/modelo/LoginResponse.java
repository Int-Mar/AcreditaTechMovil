package com.hygeonix.AcreditaTech.modelo;

/** Lo que regresa AuthServicio.iniciarSesion: token de sesión y tipo de usuario. */
public class LoginResponse {

    private String token;
    /** 1 = trabajador, 2 = administrador (ver servicio/Reglas). */
    private int idTipoUsuario;

    public LoginResponse() { }

    public LoginResponse(String token, int idTipoUsuario) {
        this.token = token;
        this.idTipoUsuario = idTipoUsuario;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public int getIdTipoUsuario() { return idTipoUsuario; }
    public void setIdTipoUsuario(int idTipoUsuario) { this.idTipoUsuario = idTipoUsuario; }
}
