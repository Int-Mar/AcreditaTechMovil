package com.hygeonix.AcreditaTech.modelo;

public class EditarPerfilRequest {

    private String nombre;
    private String telefono;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public EditarPerfilRequest() { }

    // Junta el nombre y el teléfono nuevos que el usuario quiere guardar en su perfil.
    public EditarPerfilRequest(String nombre, String telefono) {
        this.nombre = nombre;
        this.telefono = telefono;
    }

    // Regresa y cambia el nombre nuevo.
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    // Regresa y cambia el teléfono nuevo.
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}
