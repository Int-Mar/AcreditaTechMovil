package com.hygeonix.AcreditaTech.modelo;

/** Lo que regresa PerfilServicio.verPerfil: el usuario sin contraseña. */
public class PerfilResponse {

    private Usuario perfil;

    public PerfilResponse() { }

    public PerfilResponse(Usuario perfil) {
        this.perfil = perfil;
    }

    public Usuario getPerfil() { return perfil; }
    public void setPerfil(Usuario perfil) { this.perfil = perfil; }
}
