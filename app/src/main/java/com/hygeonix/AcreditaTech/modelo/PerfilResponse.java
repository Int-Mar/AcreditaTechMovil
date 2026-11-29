package com.hygeonix.AcreditaTech.modelo;

public class PerfilResponse {

    private Usuario perfil;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public PerfilResponse() { }

    // Crea la respuesta con los datos del perfil del usuario.
    public PerfilResponse(Usuario perfil) {
        this.perfil = perfil;
    }

    // Regresa y cambia los datos del perfil.
    public Usuario getPerfil() { return perfil; }
    public void setPerfil(Usuario perfil) { this.perfil = perfil; }
}
