package com.hygeonix.AcreditaTech.modelo;

public class PerfilResponse {

    private Usuario perfil;

    public PerfilResponse() { }

    public PerfilResponse(Usuario perfil) {
        this.perfil = perfil;
    }

    public Usuario getPerfil() { return perfil; }
    public void setPerfil(Usuario perfil) { this.perfil = perfil; }
}
