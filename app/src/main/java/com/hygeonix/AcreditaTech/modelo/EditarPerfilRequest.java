package com.hygeonix.AcreditaTech.modelo;

/**
 * Datos para PerfilServicio.editarPerfil (antes PUT /api/perfil). Solo nombre y teléfono
 * (la alcaldía y el oficio no se editan).
 */
public class EditarPerfilRequest {
    public String nombre;
    public String telefono;

    public EditarPerfilRequest(String nombre, String telefono) {
        this.nombre = nombre;
        this.telefono = telefono;
    }
}
