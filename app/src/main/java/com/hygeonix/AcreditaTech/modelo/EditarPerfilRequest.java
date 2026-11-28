package com.hygeonix.AcreditaTech.modelo;

/** Datos para PerfilServicio.editarPerfil: solo nombre y teléfono. */
public class EditarPerfilRequest {

    private String nombre;
    private String telefono;

    public EditarPerfilRequest() { }

    public EditarPerfilRequest(String nombre, String telefono) {
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}
