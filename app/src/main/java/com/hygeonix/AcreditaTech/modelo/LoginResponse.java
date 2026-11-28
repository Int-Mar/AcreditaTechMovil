package com.hygeonix.AcreditaTech.modelo;

/** Lo que regresa AuthServicio.iniciarSesion: token de sesión y tipo de usuario. */
public class LoginResponse {
    public String mensaje;
    public String token;
    /** 1 = trabajador, 2 = administrador (ver servicio/Reglas). */
    public int id_tipo_usuario;
}
