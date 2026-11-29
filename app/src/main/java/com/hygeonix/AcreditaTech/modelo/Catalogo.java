package com.hygeonix.AcreditaTech.modelo;

public class Catalogo {

    private int id;
    private String nombre;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public Catalogo() { }

    // Crea una opción de catálogo con su número y su nombre.
    public Catalogo(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    // Regresa y cambia el número de la opción.
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Regresa y cambia el nombre de la opción.
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    // Regresa el nombre de la opción; es lo que se ve en las listas para elegir.
    @Override
    public String toString() { return nombre; }
}
