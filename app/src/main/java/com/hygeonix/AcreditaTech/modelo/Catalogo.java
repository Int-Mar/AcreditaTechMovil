package com.hygeonix.AcreditaTech.modelo;

/** Un elemento de catálogo: una alcaldía (calcaldia) o un oficio (coficio). */
public class Catalogo {

    private int id;
    private String nombre;

    public Catalogo() { }

    public Catalogo(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** El nombre es lo que se ve en las listas desplegables (Spinner). */
    @Override
    public String toString() { return nombre; }
}
